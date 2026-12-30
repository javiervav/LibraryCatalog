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
import com.javiervav.librarycatalog.domain.model.BookOrderModel
import com.javiervav.librarycatalog.domain.model.ComicThemeModel
import com.javiervav.librarycatalog.domain.model.CopyStatusModel
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.test.runTest

class DefaultCatalogRepositoryTest {

    /** An operation the test gives no behaviour to fails. */
    private class FakeRemote(
        private val detailBehavior: () -> BookDetailDto = { error("Detail not expected") },
        private val searchBehavior: () -> SearchPageDto = { error("Search not expected") },
    ) : CatalogRemoteDataSource {
        val calls = mutableListOf<Pair<String, Int>>()
        val detailCalls = mutableListOf<String>()

        override suspend fun search(query: String, offset: Int): SearchPageDto {
            calls += query to offset
            return searchBehavior()
        }

        val authorCalls = mutableListOf<Triple<String, String, Int>>()

        override suspend fun searchByAuthor(
            authorityId: String,
            sortBy: String,
            offset: Int,
        ): SearchPageDto {
            authorCalls += Triple(authorityId, sortBy, offset)
            return searchBehavior()
        }

        val genreCalls = mutableListOf<Triple<String, String, Int>>()

        override suspend fun searchByGenre(
            genre: String,
            sortBy: String,
            offset: Int,
        ): SearchPageDto {
            genreCalls += Triple(genre, sortBy, offset)
            return searchBehavior()
        }

        override suspend fun getBookDetail(biblionumber: String): BookDetailDto {
            detailCalls += biblionumber
            return detailBehavior()
        }
    }

    private val page = SearchPageDto(
        results = listOf(
            SearchResultDto("7", "Title", listOf("Author"), ", 1999", true, emptyList(), false),
        ),
        hasNextPage = true,
        totalCount = 1,
    )

    private fun repository(
        remote: FakeRemote,
        local: FakeFavoritesLocalDataSource = FakeFavoritesLocalDataSource(),
    ) = DefaultCatalogRepository(remote, local)

    @Test
    fun `success converts the page to the domain model`() = runTest {
        val repository = repository(FakeRemote { page })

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
        val repository = repository(FakeRemote { throw IOException("down") })

        assertEquals(Outcome.Failure(CatalogError.Network), repository.searchBooks("a", 0))
    }

    @Test
    fun `SourceException is Source`() = runTest {
        val repository = repository(FakeRemote { throw SourceException("bad") })

        assertEquals(Outcome.Failure(CatalogError.Source), repository.searchBooks("a", 0))
    }

    @Test
    fun `cancellation is rethrown`() = runTest {
        val repository = repository(FakeRemote { throw CancellationException("cancelled") })

        assertFailsWith<CancellationException> { repository.searchBooks("a", 0) }
    }

    private fun authorPage(vararg ids: String, totalCount: Int?) = SearchPageDto(
        results = ids.map {
            SearchResultDto(it, "Title", emptyList(), null, true, emptyList(), false)
        },
        hasNextPage = false,
        totalCount = totalCount,
    )

    private suspend fun booksByAuthor(dto: SearchPageDto, page: Int = 0) =
        repository(FakeRemote { dto })
            .getBooksByAuthor(AuthorId("109788"), BookOrderModel.NEWEST_FIRST, page)

    @Test
    fun `books by author return every book and the announced total as is`() = runTest {
        for (announced in listOf(16, null)) {
            val outcome = booksByAuthor(authorPage("6", "7", "8", totalCount = announced))

            val value = (outcome as Outcome.Success).value
            assertEquals(listOf("6", "7", "8"), value.books.map { it.id.value })
            assertEquals(announced, value.totalCount)
        }
    }

    @Test
    fun `books by author forwards the author and offset`() = runTest {
        val remote = FakeRemote { authorPage(totalCount = 1) }
        val repository = DefaultCatalogRepository(remote, FakeFavoritesLocalDataSource())

        repository.getBooksByAuthor(AuthorId("109788"), BookOrderModel.NEWEST_FIRST, 1)
        repository.getBooksByAuthor(AuthorId("109788"), BookOrderModel.OLDEST_FIRST, 1)

        assertEquals(
            listOf(Triple("109788", "pubdate_dsc", 20), Triple("109788", "pubdate_asc", 20)),
            remote.authorCalls,
        )
    }

    @Test
    fun `books by author failures are converted`() = runTest {
        for ((failure, expected) in listOf(
            IOException("down") to CatalogError.Network,
            SourceException("bad") to CatalogError.Source,
        )) {
            val repository = repository(FakeRemote { throw failure })

            assertEquals(
                Outcome.Failure(expected),
                repository.getBooksByAuthor(AuthorId("1"), BookOrderModel.NEWEST_FIRST, 0),
            )
        }
    }

    @Test
    fun `comics by theme forwards the genre name, the order and the offset`() = runTest {
        val remote = FakeRemote { authorPage(totalCount = 1) }
        val repository = DefaultCatalogRepository(remote, FakeFavoritesLocalDataSource())

        repository.getComicsByTheme(ComicThemeModel.HORROR, BookOrderModel.MOST_POPULAR, 0)
        repository.getComicsByTheme(ComicThemeModel.SUPERHERO, BookOrderModel.NEWEST_FIRST, 1)
        repository.getComicsByTheme(ComicThemeModel.SUPERHERO, BookOrderModel.OLDEST_FIRST, 2)

        assertEquals(
            listOf(
                Triple("Cómic de terror", "popularity_dsc", 0),
                Triple("Cómic de superhéroes", "pubdate_dsc", 20),
                Triple("Cómic de superhéroes", "pubdate_asc", 40),
            ),
            remote.genreCalls,
        )
    }

    @Test
    fun `comics by theme keep the received order and the announced total`() = runTest {
        for (announced in listOf(160, null)) {
            val repository = DefaultCatalogRepository(
                FakeRemote { authorPage("8", "6", "7", totalCount = announced) },
                FakeFavoritesLocalDataSource(),
            )

            val outcome =
                repository.getComicsByTheme(ComicThemeModel.MANGA, BookOrderModel.MOST_POPULAR, 0)

            val value = (outcome as Outcome.Success).value
            assertEquals(listOf("8", "6", "7"), value.books.map { it.id.value })
            assertEquals(announced, value.totalCount)
        }
    }

    @Test
    fun `comics by theme failures are converted`() = runTest {
        for ((failure, expected) in listOf(
            IOException("down") to CatalogError.Network,
            SourceException("bad") to CatalogError.Source,
        )) {
            val remote = FakeRemote { throw failure }
            val repository = DefaultCatalogRepository(remote, FakeFavoritesLocalDataSource())

            assertEquals(
                Outcome.Failure(expected),
                repository.getComicsByTheme(ComicThemeModel.EROTIC, BookOrderModel.MOST_POPULAR, 0),
            )
        }
    }

    private fun storedFavorite(id: String, coverIsbn: String? = null) = FavoriteWithShelfMarks(
        favorite = FavoriteEntity(
            biblionumber = id,
            title = "T",
            year = null,
            addedOrder = 0,
            coverIsbn = coverIsbn,
            localCoverId = null,
        ),
        authors = emptyList(),
        shelfMarks = listOf(ShelfMarkEntity(id, 0, "OLD", "Sala")),
    )

    private fun availableItem(library: String, callNumber: String) =
        ItemDto(library, "Sala", callNumber, "InStock", "available", "Dispoñible", null)

    private fun detailDto(
        isbns: List<String> = listOf("1"),
        slot: Boolean = false,
        subjects: List<String> = emptyList(),
    ) = BookDetailDto(
        biblionumber = "9",
        title = "Title",
        authors = listOf("Author"),
        rawDate = ", 2020",
        publisher = "Publisher",
        isbns = isbns,
        summary = null,
        items = listOf(
            availableItem("Town – Miguel González Garcés", "N A"),
            availableItem("Other library", "N B"),
        ),
        hasLocalCoverSlot = slot,
        linkedAuthors = emptyList(),
        subjects = subjects,
    )

    @Test
    fun `detail success converts and asks for the biblionumber`() = runTest {
        val remote = FakeRemote(detailBehavior = { detailDto() })

        val outcome = repository(remote).getBookDetail(BookId("9"))

        val value = (outcome as Outcome.Success).value
        assertEquals(listOf("9"), remote.detailCalls)
        assertEquals(BookId("9"), value.id)
        assertEquals("2020", value.year)
        assertEquals(1, value.copies.size)
        assertEquals(CopyStatusModel.Available, value.copies.single().status)
    }

    @Test
    fun `detail gives the themes of its subjects with a single request`() = runTest {
        val remote = FakeRemote(
            detailBehavior = {
                detailDto(subjects = listOf("Cómic de terror", "Novela histórica"))
            },
        )

        val outcome = repository(remote).getBookDetail(BookId("9"))

        assertEquals(setOf(ComicThemeModel.HORROR), (outcome as Outcome.Success).value.themes)
        assertEquals(listOf("9"), remote.detailCalls)
        assertEquals(emptyList(), remote.genreCalls)
    }

    @Test
    fun `detail IOException is Network`() = runTest {
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { throw IOException("down") }),
            FakeFavoritesLocalDataSource(),
        )

        assertEquals(Outcome.Failure(CatalogError.Network), repository.getBookDetail(BookId("9")))
    }

    @Test
    fun `detail SourceException is Source`() = runTest {
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { throw SourceException("bad") }),
            FakeFavoritesLocalDataSource(),
        )

        assertEquals(Outcome.Failure(CatalogError.Source), repository.getBookDetail(BookId("9")))
    }

    @Test
    fun `detail NotFoundException is NotFound`() = runTest {
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { throw NotFoundException("gone") }),
            FakeFavoritesLocalDataSource(),
        )

        assertEquals(Outcome.Failure(CatalogError.NotFound), repository.getBookDetail(BookId("9")))
    }

    @Test
    fun `detail cancellation is rethrown`() = runTest {
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { throw CancellationException("cancelled") }),
            FakeFavoritesLocalDataSource(),
        )

        assertFailsWith<CancellationException> { repository.getBookDetail(BookId("9")) }
    }

    @Test
    fun `detail success refreshes the shelf marks of a favorite without creating one`() = runTest {
        val local = FakeFavoritesLocalDataSource()
        val remote = FakeRemote(detailBehavior = { detailDto() })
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
            FakeRemote(detailBehavior = { detailDto(isbns = listOf("8484311511")) }),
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
            FakeRemote(detailBehavior = { detailDto(isbns = emptyList(), slot = true) }),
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
            FakeRemote(detailBehavior = { detailDto(isbns = emptyList()) }),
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
            FakeRemote(detailBehavior = { detailDto(isbns = listOf("8484311511")) }),
            local,
        )

        repository.getBookDetail(BookId("9"))

        assertEquals(listOf(storedFavorite("5")), local.stored)
    }

    @Test
    fun `detail failure leaves the stored favorite untouched`() = runTest {
        val failures = listOf(
            IOException("down"),
            SourceException("bad"),
            NotFoundException("gone"),
        )
        for (failure in failures) {
            val local = FakeFavoritesLocalDataSource()
            local.insert(storedFavorite("9", coverIsbn = "9788484311515"))
            val repository = DefaultCatalogRepository(
                FakeRemote(detailBehavior = { throw failure }),
                local,
            )

            repository.getBookDetail(BookId("9"))

            assertEquals(emptyList(), local.refreshCalls, "$failure")
            assertEquals(
                listOf(storedFavorite("9", coverIsbn = "9788484311515")),
                local.stored,
                "$failure",
            )
        }
    }

    @Test
    fun `search does not touch the local source`() = runTest {
        val local = FakeFavoritesLocalDataSource()

        DefaultCatalogRepository(FakeRemote { page }, local).searchBooks("a", 0)

        assertEquals(emptyList(), local.refreshCalls)
    }
}
