package com.javiervav.librarycatalog.data.repository

import com.javiervav.librarycatalog.data.datasource.local.FakeFavoritesLocalDataSource
import com.javiervav.librarycatalog.data.datasource.remote.CatalogRemoteDataSource
import com.javiervav.librarycatalog.data.datasource.remote.NotFoundException
import com.javiervav.librarycatalog.data.datasource.remote.SourceException
import com.javiervav.librarycatalog.data.datasource.remote.ThemeSearchRequest
import com.javiervav.librarycatalog.data.model.BookDetailDto
import com.javiervav.librarycatalog.data.model.ItemDto
import com.javiervav.librarycatalog.data.model.SearchPageDto
import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.BookCopyModel
import com.javiervav.librarycatalog.domain.model.BookDetailModel
import com.javiervav.librarycatalog.domain.model.CopyStatusModel
import com.javiervav.librarycatalog.domain.model.ShelfMarkModel
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class DefaultFavoritesRepositoryTest {

    private class FakeRemote(var detail: () -> BookDetailDto) : CatalogRemoteDataSource {
        val detailCalls = mutableListOf<String>()
        var searchCalls = 0

        override suspend fun search(query: String, offset: Int): SearchPageDto {
            searchCalls++
            throw UnsupportedOperationException()
        }

        override suspend fun searchByAuthor(
            authorityId: String,
            sortBy: String,
            offset: Int,
        ): SearchPageDto = throw UnsupportedOperationException()

        override suspend fun searchByTheme(request: ThemeSearchRequest): SearchPageDto =
            throw UnsupportedOperationException()

        override suspend fun getBookDetail(biblionumber: String): BookDetailDto {
            detailCalls += biblionumber
            return detail()
        }
    }

    private val target = "Town – Miguel González Garcés"

    private fun dto(
        items: List<ItemDto>,
        isbns: List<String> = emptyList(),
        slot: Boolean = false,
        subjects: List<String> = emptyList(),
    ) = BookDetailDto(
        biblionumber = "9",
        title = "Title",
        authors = listOf("Author"),
        rawDate = ", 2020",
        publisher = null,
        isbns = isbns,
        summary = null,
        items = items,
        hasLocalCoverSlot = slot,
        linkedAuthors = emptyList(),
        subjects = subjects,
    )

    private fun item(library: String, call: String, available: Boolean) = ItemDto(
        homeLibrary = library,
        shelvingLocation = "Sala",
        callNumber = call,
        availability = if (available) "InStock" else "OutOfStock",
        statusClass = if (available) "available" else "checkedout",
        statusLabel = null,
        dueDate = null,
    )

    private val book = BookDetailModel(
        id = BookId("9"),
        title = "Title",
        authors = listOf("A", "B"),
        year = "2020",
        publisher = null,
        isbns = emptyList(),
        summary = null,
        copies = listOf(
            BookCopyModel(CopyStatusModel.Available, "N A", "Sala"),
            BookCopyModel(CopyStatusModel.CheckedOut("01/01/2027"), null, null),
        ),
        coverIsbn = null,
        localCoverId = null,
        linkedAuthors = emptyList(),
        themes = emptySet(),
        isForChildren = false,
        childrenThemes = emptySet(),
    )

    private val local = FakeFavoritesLocalDataSource()
    private val remote = FakeRemote { dto(emptyList()) }
    private val repository = DefaultFavoritesRepository(local, remote)

    @Test
    fun `add stores the book and it is observed as favorite`() = runTest {
        repository.addFavorite(book)

        val favorite = repository.observeFavorites().first().single()
        assertEquals(BookId("9"), favorite.id)
        assertEquals(listOf("A", "B"), favorite.authors)
        assertEquals(listOf(ShelfMarkModel("N A", "Sala"), ShelfMarkModel(null, null)), favorite.shelfMarks)
        assertEquals(true, repository.observeIsFavorite(BookId("9")).first())
    }

    @Test
    fun `add stores the cover key of the book`() = runTest {
        repository.addFavorite(book.copy(coverIsbn = "9788484311515", localCoverId = null))
        repository.addFavorite(book.copy(id = BookId("10"), coverIsbn = null, localCoverId = "10"))

        val stored = local.stored.associate { it.favorite.biblionumber to it.favorite }
        assertEquals("9788484311515", stored.getValue("9").coverIsbn)
        assertEquals(null, stored.getValue("9").localCoverId)
        assertEquals(null, stored.getValue("10").coverIsbn)
        assertEquals("10", stored.getValue("10").localCoverId)
        val observed = repository.observeFavorites().first().associateBy { it.id.value }
        assertEquals("9788484311515", observed.getValue("9").coverIsbn)
        assertEquals("10", observed.getValue("10").localCoverId)
    }

    @Test
    fun `add is idempotent`() = runTest {
        repository.addFavorite(book)
        repository.addFavorite(book.copy(title = "Other"))

        val favorites = repository.observeFavorites().first()
        assertEquals(1, favorites.size)
        assertEquals("Title", favorites.single().title)
    }

    @Test
    fun `remove deletes the favorite and removing a missing one does nothing`() = runTest {
        repository.addFavorite(book)

        repository.removeFavorite(BookId("9"))
        repository.removeFavorite(BookId("9"))

        assertEquals(emptyList(), repository.observeFavorites().first())
        assertEquals(false, repository.observeIsFavorite(BookId("9")).first())
    }

    @Test
    fun `check with an available copy returns true and updates the shelf marks`() = runTest {
        repository.addFavorite(book)
        remote.detail = {
            dto(listOf(item(target, "N NEW", true), item("Other library", "N X", true)))
        }

        val outcome = repository.checkAvailability(BookId("9"))

        assertEquals(Outcome.Success(true), outcome)
        assertEquals(listOf("9"), remote.detailCalls)
        assertEquals(
            listOf(ShelfMarkModel("N NEW", "Sala")),
            repository.observeFavorites().first().single().shelfMarks,
        )
    }

    @Test
    fun `check with success fills the cover key of an old favorite`() = runTest {
        repository.addFavorite(book)
        remote.detail = { dto(listOf(item(target, "N A", true)), isbns = listOf("8484311511")) }

        repository.checkAvailability(BookId("9"))

        val favorite = repository.observeFavorites().first().single()
        assertEquals("9788484311515", favorite.coverIsbn)
        assertEquals(null, favorite.localCoverId)
    }

    @Test
    fun `check with success stores the local cover id and can reset the key to null`() = runTest {
        repository.addFavorite(book.copy(coverIsbn = "9788484311515"))
        remote.detail = { dto(listOf(item(target, "N A", true)), slot = true) }

        repository.checkAvailability(BookId("9"))
        assertEquals("9", repository.observeFavorites().first().single().localCoverId)
        assertEquals(null, repository.observeFavorites().first().single().coverIsbn)

        remote.detail = { dto(listOf(item(target, "N A", true))) }
        repository.checkAvailability(BookId("9"))
        assertEquals(null, repository.observeFavorites().first().single().localCoverId)
    }

    @Test
    fun `check stores the same whatever the subjects of the detail are`() = runTest {
        repository.addFavorite(book)
        val items = listOf(item(target, "N A", true))
        remote.detail = { dto(items) }
        repository.checkAvailability(BookId("9"))
        val storedWithoutSubjects = local.stored

        remote.detail = { dto(items, subjects = listOf("Cómic de terror")) }
        repository.checkAvailability(BookId("9"))

        assertEquals(storedWithoutSubjects, local.stored)
        assertEquals(local.refreshCalls.first(), local.refreshCalls.last())
    }

    @Test
    fun `check with only unavailable copies returns false`() = runTest {
        repository.addFavorite(book)
        remote.detail = { dto(listOf(item(target, "N A", false), item("Other library", "N X", true))) }

        assertEquals(Outcome.Success(false), repository.checkAvailability(BookId("9")))
    }

    @Test
    fun `check with no copies returns false and empties the shelf marks`() = runTest {
        repository.addFavorite(book)
        remote.detail = { dto(listOf(item("Other library", "N X", true))) }

        assertEquals(Outcome.Success(false), repository.checkAvailability(BookId("9")))
        assertEquals(emptyList(), repository.observeFavorites().first().single().shelfMarks)
    }

    @Test
    fun `check of a book that is no longer a favorite does not create it`() = runTest {
        remote.detail = { dto(listOf(item(target, "N A", true))) }

        assertEquals(Outcome.Success(true), repository.checkAvailability(BookId("9")))
        assertEquals(emptyList(), repository.observeFavorites().first())
        assertEquals(1, local.refreshCalls.size)
    }

    @Test
    fun `check failures map to errors and keep the stored copy`() = runTest {
        repository.addFavorite(book.copy(coverIsbn = "9788484311515"))
        val cases = listOf(
            IOException("down") to CatalogError.Network,
            SourceException("bad") to CatalogError.Source,
            NotFoundException("gone") to CatalogError.NotFound,
        )

        for ((exception, error) in cases) {
            remote.detail = { throw exception }
            assertEquals(Outcome.Failure(error), repository.checkAvailability(BookId("9")))
        }

        assertEquals(0, local.refreshCalls.size)
        assertEquals(2, repository.observeFavorites().first().single().shelfMarks.size)
        assertEquals("9788484311515", repository.observeFavorites().first().single().coverIsbn)
    }

    @Test
    fun `check rethrows cancellation`() = runTest {
        remote.detail = { throw CancellationException("cancelled") }

        assertFailsWith<CancellationException> { repository.checkAvailability(BookId("9")) }
    }

    private suspend fun addBooks(vararg ids: String) {
        // Each insert goes on top, so the observed order is the reverse of the insertion order.
        ids.forEach { repository.addFavorite(book.copy(id = BookId(it))) }
    }

    private suspend fun observedIds() = repository.observeFavorites().first().map { it.id.value }

    @Test
    fun `reorder forwards the ids as strings in order and the observed list follows`() = runTest {
        addBooks("1", "2", "3")
        assertEquals(listOf("3", "2", "1"), observedIds())

        repository.reorderFavorites(listOf(BookId("1"), BookId("3"), BookId("2")))

        assertEquals(listOf("1", "3", "2"), observedIds())
    }

    @Test
    fun `reorder ignores unknown ids and keeps saved ids missing from the request on top`() = runTest {
        addBooks("1", "2", "3", "4")

        repository.reorderFavorites(listOf(BookId("1"), BookId("99"), BookId("3")))

        // 4 and 2 were missing: on top in their current order.
        assertEquals(listOf("4", "2", "1", "3"), observedIds())
    }

    @Test
    fun `reorder with the same order does not write`() = runTest {
        addBooks("1", "2")
        val before = local.stored

        repository.reorderFavorites(listOf(BookId("2"), BookId("1")))

        assertSame(before, local.stored)
    }
}
