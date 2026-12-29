package com.javiervav.librarycatalog.data.repository

import com.javiervav.librarycatalog.data.datasource.local.FakeComicNewsLocalDataSource
import com.javiervav.librarycatalog.data.datasource.remote.ComicNewsRemoteDataSource
import com.javiervav.librarycatalog.data.datasource.remote.ListUnavailableException
import com.javiervav.librarycatalog.data.datasource.remote.SourceException
import com.javiervav.librarycatalog.data.model.ComicNewsPageDto
import com.javiervav.librarycatalog.data.model.ComicNewsRowDto
import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.ComicNewsError
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.ComicNewsBookModel
import com.javiervav.librarycatalog.domain.model.ComicNewsStatusModel
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

private class FakeComicNewsRemoteDataSource : ComicNewsRemoteDataSource {
    var ids: List<String> = emptyList()
    var page = ComicNewsPageDto(rows = emptyList(), hasNextPage = false)
    var failure: Exception? = null
    var gate: CompletableDeferred<Unit>? = null
    var idRequests = 0
    val pageRequests = mutableListOf<Int>()

    override suspend fun getPage(page: Int): ComicNewsPageDto {
        pageRequests += page
        failure?.let { throw it }
        return this.page
    }

    override suspend fun getAllIds(): List<String> {
        idRequests++
        gate?.await()
        failure?.let { throw it }
        return ids
    }
}

private class MutableClock(var day: LocalDate) : Clock() {
    override fun instant(): Instant = day.atTime(12, 0).toInstant(ZoneOffset.UTC)
    override fun getZone(): ZoneId = ZoneOffset.UTC
    override fun withZone(zone: ZoneId): Clock = this
}

private fun row(
    biblionumber: String,
    isbns: List<String> = emptyList(),
    hasLocalCoverSlot: Boolean = false,
) = ComicNewsRowDto(biblionumber, "Title $biblionumber", "Surname, Name", isbns, hasLocalCoverSlot)

class DefaultComicNewsRepositoryTest {

    private val firstDay = LocalDate.of(2026, 12, 29)
    private val clock = MutableClock(firstDay)
    private val remote = FakeComicNewsRemoteDataSource()
    private val local = FakeComicNewsLocalDataSource()
    private val repository = DefaultComicNewsRepository(remote, local, clock)

    private val success = Outcome.Success(Unit)

    private suspend fun DefaultComicNewsRepository.status() = observeStatus().first()

    private suspend fun DefaultComicNewsRepository.books(): List<ComicNewsBookModel> =
        (getPage(0) as Outcome.Success).value.books

    private suspend fun DefaultComicNewsRepository.newIds(): List<String> =
        books().filter { it.isNew }.map { it.id.value }

    /** A first check with "1", then the next day one that brings "2" and "3". */
    private suspend fun twoNewComics() {
        remote.ids = listOf("1")
        repository.checkForNews()
        clock.day = firstDay.plusDays(1)
        remote.ids = listOf("3", "2", "1")
        repository.checkForNews()
        remote.page = ComicNewsPageDto(listOf(row("3"), row("2"), row("1")), hasNextPage = false)
    }

    @Test
    fun `the first check has nothing new`() = runTest {
        remote.ids = listOf("2", "1")

        assertEquals(success, repository.checkForNews())

        assertEquals(ComicNewsStatusModel(hasUnseen = false, newCount = 0, totalCount = 2), repository.status())
    }

    @Test
    fun `a later check finds two new comics`() = runTest {
        twoNewComics()

        assertEquals(ComicNewsStatusModel(hasUnseen = true, newCount = 2, totalCount = 3), repository.status())
        assertEquals(listOf("3", "2"), repository.newIds())
    }

    @Test
    fun `a second check on the same day sends no request`() = runTest {
        repository.checkForNews()

        assertEquals(success, repository.checkForNews())

        assertEquals(1, remote.idRequests)
    }

    @Test
    fun `the next day and an earlier day send a new request`() = runTest {
        repository.checkForNews()
        clock.day = firstDay.plusDays(1)
        repository.checkForNews()
        clock.day = firstDay.minusDays(3)
        repository.checkForNews()

        assertEquals(3, remote.idRequests)
    }

    @Test
    fun `overlapping checks send one request`() = runTest {
        remote.gate = CompletableDeferred()
        val first = async { repository.checkForNews() }
        val second = async { repository.checkForNews() }
        runCurrent()

        remote.gate?.complete(Unit)

        assertEquals(success, first.await())
        assertEquals(success, second.await())
        assertEquals(1, remote.idRequests)
    }

    @Test
    fun `an empty RSS creates no baseline`() = runTest {
        repository.checkForNews()

        assertFalse(local.state.baselineDone)
        assertEquals(0, repository.status().totalCount)

        clock.day = firstDay.plusDays(1)
        remote.ids = listOf("1")
        repository.checkForNews()

        assertFalse(repository.status().hasUnseen)
    }

    @Test
    fun `without connection the day is not used up`() = runTest {
        remote.failure = UnknownHostException()

        assertEquals(Outcome.Failure(ComicNewsError.Network), repository.checkForNews())

        assertNull(local.state.lastCheckDay)
        remote.failure = null
        repository.checkForNews()
        assertEquals(2, remote.idRequests)
    }

    @Test
    fun `a timeout or an unexpected response uses up the day and clears the total`() = runTest {
        val cases = listOf(
            SocketTimeoutException() to ComicNewsError.Network,
            SourceException("bad") to ComicNewsError.Source,
            ListUnavailableException("gone") to ComicNewsError.ListUnavailable,
        )
        cases.forEachIndexed { index, (failure, error) ->
            val day = firstDay.plusDays(index * 2L)
            clock.day = day
            remote.failure = null
            repository.checkForNews()
            clock.day = day.plusDays(1)
            remote.failure = failure

            assertEquals(Outcome.Failure(error), repository.checkForNews())

            assertEquals(day.plusDays(1).toEpochDay(), local.state.lastCheckDay)
            assertNull(repository.status().totalCount)
        }
    }

    @Test
    fun `a cancelled check saves nothing`() = runTest {
        remote.failure = CancellationException()

        assertFailsWith<CancellationException> { repository.checkForNews() }

        assertNull(local.state.lastCheckDay)
    }

    @Test
    fun `getPage asks for the 1-based page and maps the rows`() = runTest {
        remote.page = ComicNewsPageDto(
            rows = listOf(
                row("10", isbns = listOf("978-84-15628-07-1"), hasLocalCoverSlot = true),
                row("11", hasLocalCoverSlot = true),
            ),
            hasNextPage = true,
        )

        val page = (repository.getPage(2) as Outcome.Success).value

        assertEquals(listOf(3), remote.pageRequests)
        assertTrue(page.hasMore)
        assertEquals(
            listOf(
                ComicNewsBookModel(BookId("10"), "Title 10", "Surname, Name", "9788415628071", null, false),
                ComicNewsBookModel(BookId("11"), "Title 11", "Surname, Name", null, "11", false),
            ),
            page.books,
        )
    }

    @Test
    fun `a page without baseline stores nothing`() = runTest {
        remote.page = ComicNewsPageDto(listOf(row("1")), hasNextPage = false)

        assertEquals(emptyList(), repository.newIds())

        assertTrue(local.comics.isEmpty())
    }

    @Test
    fun `with a baseline getPage finds an unknown id`() = runTest {
        remote.ids = listOf("1")
        repository.checkForNews()
        remote.page = ComicNewsPageDto(listOf(row("2"), row("1")), hasNextPage = false)

        assertEquals(listOf("2"), repository.newIds())
        assertTrue(repository.status().hasUnseen)

        repository.markAllSeen()

        assertFalse(repository.status().hasUnseen)
        assertEquals(listOf("2"), repository.newIds())
    }

    @Test
    fun `getPage maps each failure`() = runTest {
        val cases = listOf(
            IOException() to ComicNewsError.Network,
            ConnectException() to ComicNewsError.Network,
            SourceException("bad") to ComicNewsError.Source,
            ListUnavailableException("gone") to ComicNewsError.ListUnavailable,
        )
        cases.forEach { (failure, error) ->
            remote.failure = failure

            assertEquals(Outcome.Failure(error), repository.getPage(0))
        }
        assertNull(local.state.lastCheckDay)
    }

    @Test
    fun `markAllSeen turns the dot off and keeps the comics new`() = runTest {
        twoNewComics()

        repository.markAllSeen()
        repository.markAllSeen()

        assertEquals(ComicNewsStatusModel(hasUnseen = false, newCount = 2, totalCount = 3), repository.status())
        assertEquals(listOf("3", "2"), repository.newIds())
    }

    @Test
    fun `after a new launch the seen comics are not new`() = runTest {
        twoNewComics()
        repository.markAllSeen()

        val relaunched = DefaultComicNewsRepository(remote, local, clock)

        assertEquals(ComicNewsStatusModel(hasUnseen = false, newCount = 0, totalCount = 3), relaunched.status())
        assertEquals(emptyList(), relaunched.newIds())
    }

    @Test
    fun `only a missing connection leaves the daily check unused`() {
        assertFalse(consumesDailyCheck(UnknownHostException()))
        assertFalse(consumesDailyCheck(ConnectException()))
        assertFalse(consumesDailyCheck(NoRouteToHostException()))
        assertTrue(consumesDailyCheck(SocketTimeoutException()))
        assertTrue(consumesDailyCheck(SourceException("bad")))
    }
}
