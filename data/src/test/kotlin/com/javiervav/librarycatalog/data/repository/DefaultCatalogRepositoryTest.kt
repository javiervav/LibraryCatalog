package com.javiervav.librarycatalog.data.repository

import com.javiervav.librarycatalog.data.datasource.local.FakeFavoritesLocalDataSource
import com.javiervav.librarycatalog.data.datasource.local.FavoriteEntity
import com.javiervav.librarycatalog.data.datasource.local.FavoriteWithShelfMarks
import com.javiervav.librarycatalog.data.datasource.local.ShelfMarkEntity
import com.javiervav.librarycatalog.data.datasource.remote.CatalogRemoteDataSource
import com.javiervav.librarycatalog.data.datasource.remote.NotFoundException
import com.javiervav.librarycatalog.data.datasource.remote.SourceException
import com.javiervav.librarycatalog.data.model.BookDetailDto
import com.javiervav.librarycatalog.data.model.ItemDto
import com.javiervav.librarycatalog.data.model.SearchPageDto
import com.javiervav.librarycatalog.data.model.SearchResultDto
import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.AuthorId
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.CopyStatusModel
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.test.runTest

class DefaultCatalogRepositoryTest {

    private class FakeRemote(
        var detailBehavior: () -> BookDetailDto = { throw UnsupportedOperationException("Not used by the search tests") },
        var behavior: () -> SearchPageDto,
    ) : CatalogRemoteDataSource {
        val calls = mutableListOf<Pair<String, Int>>()
        val detailCalls = mutableListOf<String>()

        override suspend fun search(query: String, offset: Int): SearchPageDto {
            calls += query to offset
            return behavior()
        }

        val authorCalls = mutableListOf<Triple<String, Int, String>>()

        override suspend fun searchByAuthor(
            authorityId: String,
            offset: Int,
            excludedBiblionumber: String,
        ): SearchPageDto {
            authorCalls += Triple(authorityId, offset, excludedBiblionumber)
            return behavior()
        }

        override suspend fun getBookDetail(biblionumber: String): BookDetailDto {
            detailCalls += biblionumber
            return detailBehavior()
        }
    }

    private val page = SearchPageDto(
        results = listOf(SearchResultDto("7", "Title", listOf("Author"), ", 1999", true, emptyList(), false)),
        hasNextPage = true,
        totalCount = 1,
    )

    @Test
    fun `success converts the page to the domain model`() = runTest {
        val repository = DefaultCatalogRepository(FakeRemote { page }, FakeFavoritesLocalDataSource())

        val outcome = repository.searchBooks("quijote", 0)

        val value = (outcome as Outcome.Success).value
        assertEquals("7", value.books.single().id.value)
        assertEquals("1999", value.books.single().year)
        assertEquals(true, value.hasMore)
        assertEquals(1, value.totalCount)
    }

    @Test
    fun `offset is page times 20`() = runTest {
        val remote = FakeRemote { page }
        val repository = DefaultCatalogRepository(remote, FakeFavoritesLocalDataSource())

        repository.searchBooks("a", 0)
        repository.searchBooks("a", 3)

        assertEquals(listOf("a" to 0, "a" to 60), remote.calls)
    }

    @Test
    fun `IOException is Network`() = runTest {
        val repository = DefaultCatalogRepository(FakeRemote { throw IOException("down") }, FakeFavoritesLocalDataSource())

        assertEquals(Outcome.Failure(CatalogError.Network), repository.searchBooks("a", 0))
    }

    @Test
    fun `SourceException is Source`() = runTest {
        val repository = DefaultCatalogRepository(FakeRemote { throw SourceException("bad") }, FakeFavoritesLocalDataSource())

        assertEquals(Outcome.Failure(CatalogError.Source), repository.searchBooks("a", 0))
    }

    @Test
    fun `cancellation is rethrown`() = runTest {
        val repository = DefaultCatalogRepository(FakeRemote { throw CancellationException("cancelled") }, FakeFavoritesLocalDataSource())

        assertFailsWith<CancellationException> { repository.searchBooks("a", 0) }
    }

    private fun authorPage(vararg ids: String, totalCount: Int?) = SearchPageDto(
        results = ids.map { SearchResultDto(it, "Title", emptyList(), null, true, emptyList(), false) },
        hasNextPage = false,
        totalCount = totalCount,
    )

    private suspend fun booksByAuthor(dto: SearchPageDto, page: Int = 0) =
        DefaultCatalogRepository(FakeRemote { dto }, FakeFavoritesLocalDataSource())
            .getBooksByAuthor(AuthorId("109788"), BookId("7"), page)

    @Test
    fun `books by author drop the excluded book and subtract it from the total`() = runTest {
        val outcome = booksByAuthor(authorPage("6", "7", "8", totalCount = 16))

        val value = (outcome as Outcome.Success).value
        assertEquals(listOf("6", "8"), value.books.map { it.id.value })
        assertEquals(15, value.totalCount)
    }

    @Test
    fun `books by author total of one gives zero, zero stays zero and null stays null`() = runTest {
        for ((announced, expected) in listOf(1 to 0, 0 to 0, null to null)) {
            val outcome = booksByAuthor(authorPage(totalCount = announced))

            assertEquals(expected, (outcome as Outcome.Success).value.totalCount)
        }
    }

    @Test
    fun `books by author keep every book when the excluded one is absent`() = runTest {
        val outcome = booksByAuthor(authorPage("6", "8", totalCount = 16))

        val value = (outcome as Outcome.Success).value
        assertEquals(listOf("6", "8"), value.books.map { it.id.value })
        assertEquals(15, value.totalCount)
    }

    @Test
    fun `books by author forwards the author, offset and excluded book`() = runTest {
        val remote = FakeRemote { authorPage(totalCount = 1) }
        val repository = DefaultCatalogRepository(remote, FakeFavoritesLocalDataSource())

        repository.getBooksByAuthor(AuthorId("109788"), BookId("7"), 1)

        assertEquals(listOf(Triple("109788", 20, "7")), remote.authorCalls)
    }

    @Test
    fun `books by author failures are converted`() = runTest {
        for ((failure, expected) in listOf(
            IOException("down") to CatalogError.Network,
            SourceException("bad") to CatalogError.Source,
        )) {
            val repository = DefaultCatalogRepository(FakeRemote { throw failure }, FakeFavoritesLocalDataSource())

            assertEquals(Outcome.Failure(expected), repository.getBooksByAuthor(AuthorId("1"), BookId("7"), 0))
        }
    }

    private fun storedFavorite(id: String, coverIsbn: String? = null) = FavoriteWithShelfMarks(
        favorite = FavoriteEntity(id, "T", null, addedOrder = 0, coverIsbn = coverIsbn, localCoverId = null),
        authors = emptyList(),
        shelfMarks = listOf(ShelfMarkEntity(id, 0, "OLD", "Sala")),
    )

    private fun detailDto(isbns: List<String> = listOf("1"), slot: Boolean = false) = BookDetailDto(
        biblionumber = "9",
        title = "Title",
        authors = listOf("Author"),
        rawDate = ", 2020",
        publisher = "Publisher",
        isbns = isbns,
        summary = null,
        items = listOf(
            ItemDto("Town – Miguel González Garcés", "Sala", "N A", "InStock", "available", "Dispoñible", null),
            ItemDto("Other library", "Sala", "N B", "InStock", "available", "Dispoñible", null),
        ),
        hasLocalCoverSlot = slot,
        linkedAuthors = emptyList(),
    )

    @Test
    fun `detail success converts and asks for the biblionumber`() = runTest {
        val remote = FakeRemote(detailBehavior = { detailDto() }) { page }

        val outcome = DefaultCatalogRepository(remote, FakeFavoritesLocalDataSource()).getBookDetail(BookId("9"))

        val value = (outcome as Outcome.Success).value
        assertEquals(listOf("9"), remote.detailCalls)
        assertEquals(BookId("9"), value.id)
        assertEquals("2020", value.year)
        assertEquals(1, value.copies.size)
        assertEquals(CopyStatusModel.Available, value.copies.single().status)
    }

    @Test
    fun `detail IOException is Network`() = runTest {
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { throw IOException("down") }) { page },
            FakeFavoritesLocalDataSource(),
        )

        assertEquals(Outcome.Failure(CatalogError.Network), repository.getBookDetail(BookId("9")))
    }

    @Test
    fun `detail SourceException is Source`() = runTest {
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { throw SourceException("bad") }) { page },
            FakeFavoritesLocalDataSource(),
        )

        assertEquals(Outcome.Failure(CatalogError.Source), repository.getBookDetail(BookId("9")))
    }

    @Test
    fun `detail NotFoundException is NotFound`() = runTest {
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { throw NotFoundException("gone") }) { page },
            FakeFavoritesLocalDataSource(),
        )

        assertEquals(Outcome.Failure(CatalogError.NotFound), repository.getBookDetail(BookId("9")))
    }

    @Test
    fun `detail cancellation is rethrown`() = runTest {
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { throw CancellationException("cancelled") }) { page },
            FakeFavoritesLocalDataSource(),
        )

        assertFailsWith<CancellationException> { repository.getBookDetail(BookId("9")) }
    }

    @Test
    fun `detail success refreshes the shelf marks of a favorite without creating one`() = runTest {
        val local = FakeFavoritesLocalDataSource()
        val remote = FakeRemote(detailBehavior = { detailDto() }) { page }
        val repository = DefaultCatalogRepository(remote, local)

        repository.getBookDetail(BookId("9"))

        assertEquals(1, remote.detailCalls.size)
        assertEquals(listOf("9"), local.refreshCalls.map { it.biblionumber })
        assertEquals(listOf("N A"), local.refreshCalls.single().shelfMarks.map { it.callNumber })
        assertEquals(0, local.stored.size)
    }

    @Test
    fun `detail of a favorite without key writes shelf marks and key together`() = runTest {
        val local = FakeFavoritesLocalDataSource()
        local.insert(storedFavorite("9"))
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { detailDto(isbns = listOf("8484311511")) }) { page },
            local,
        )

        repository.getBookDetail(BookId("9"))

        val favorite = local.stored.single()
        assertEquals("9788484311515", favorite.favorite.coverIsbn)
        assertEquals(null, favorite.favorite.localCoverId)
        assertEquals(listOf("N A"), favorite.shelfMarks.map { it.callNumber })
    }

    @Test
    fun `detail of a favorite with local slot stores the local cover id`() = runTest {
        val local = FakeFavoritesLocalDataSource()
        local.insert(storedFavorite("9"))
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { detailDto(isbns = emptyList(), slot = true) }) { page },
            local,
        )

        repository.getBookDetail(BookId("9"))

        assertEquals(null, local.stored.single().favorite.coverIsbn)
        assertEquals("9", local.stored.single().favorite.localCoverId)
    }

    @Test
    fun `detail of a favorite can set the stored key back to null`() = runTest {
        val local = FakeFavoritesLocalDataSource()
        local.insert(storedFavorite("9", coverIsbn = "9788484311515"))
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { detailDto(isbns = emptyList()) }) { page },
            local,
        )

        repository.getBookDetail(BookId("9"))

        assertEquals(null, local.stored.single().favorite.coverIsbn)
        assertEquals(null, local.stored.single().favorite.localCoverId)
    }

    @Test
    fun `detail of a non favorite writes nothing`() = runTest {
        val local = FakeFavoritesLocalDataSource()
        local.insert(storedFavorite("5"))
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { detailDto(isbns = listOf("8484311511")) }) { page },
            local,
        )

        repository.getBookDetail(BookId("9"))

        assertEquals(listOf(storedFavorite("5")), local.stored)
    }

    @Test
    fun `detail failure leaves the stored favorite untouched`() = runTest {
        val local = FakeFavoritesLocalDataSource()
        local.insert(storedFavorite("9", coverIsbn = "9788484311515"))
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { throw SourceException("bad") }) { page },
            local,
        )

        repository.getBookDetail(BookId("9"))

        assertEquals(listOf(storedFavorite("9", coverIsbn = "9788484311515")), local.stored)
    }

    @Test
    fun `detail failure does not touch the local source`() = runTest {
        val local = FakeFavoritesLocalDataSource()
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { throw IOException("down") }) { page },
            local,
        )

        repository.getBookDetail(BookId("9"))

        assertEquals(emptyList(), local.refreshCalls)
    }

    @Test
    fun `search does not touch the local source`() = runTest {
        val local = FakeFavoritesLocalDataSource()

        DefaultCatalogRepository(FakeRemote { page }, local).searchBooks("a", 0)

        assertEquals(emptyList(), local.refreshCalls)
    }
}
