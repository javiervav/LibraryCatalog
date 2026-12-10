package com.javiervav.librarycatalog.data.repository

import com.javiervav.librarycatalog.data.datasource.remote.CatalogRemoteDataSource
import com.javiervav.librarycatalog.data.datasource.remote.NotFoundException
import com.javiervav.librarycatalog.data.datasource.remote.SourceException
import com.javiervav.librarycatalog.data.model.BookDetailDto
import com.javiervav.librarycatalog.data.model.ItemDto
import com.javiervav.librarycatalog.data.model.SearchPageDto
import com.javiervav.librarycatalog.data.model.SearchResultDto
import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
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

        override suspend fun getBookDetail(biblionumber: String): BookDetailDto {
            detailCalls += biblionumber
            return detailBehavior()
        }
    }

    private val page = SearchPageDto(
        results = listOf(SearchResultDto("7", "Title", listOf("Author"), ", 1999", true)),
        hasNextPage = true,
        totalCount = 1,
    )

    @Test
    fun `success converts the page to the domain model`() = runTest {
        val repository = DefaultCatalogRepository(FakeRemote { page })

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
        val repository = DefaultCatalogRepository(remote)

        repository.searchBooks("a", 0)
        repository.searchBooks("a", 3)

        assertEquals(listOf("a" to 0, "a" to 60), remote.calls)
    }

    @Test
    fun `IOException is Network`() = runTest {
        val repository = DefaultCatalogRepository(FakeRemote { throw IOException("down") })

        assertEquals(Outcome.Failure(CatalogError.Network), repository.searchBooks("a", 0))
    }

    @Test
    fun `SourceException is Source`() = runTest {
        val repository = DefaultCatalogRepository(FakeRemote { throw SourceException("bad") })

        assertEquals(Outcome.Failure(CatalogError.Source), repository.searchBooks("a", 0))
    }

    @Test
    fun `cancellation is rethrown`() = runTest {
        val repository = DefaultCatalogRepository(FakeRemote { throw CancellationException("cancelled") })

        assertFailsWith<CancellationException> { repository.searchBooks("a", 0) }
    }

    private fun detailDto() = BookDetailDto(
        biblionumber = "9",
        title = "Title",
        authors = listOf("Author"),
        rawDate = ", 2020",
        publisher = "Publisher",
        isbns = listOf("1"),
        summary = null,
        items = listOf(
            ItemDto("Town – Miguel González Garcés", "Sala", "N A", "InStock", "available", "Dispoñible", null),
            ItemDto("Other library", "Sala", "N B", "InStock", "available", "Dispoñible", null),
        ),
    )

    @Test
    fun `detail success converts and asks for the biblionumber`() = runTest {
        val remote = FakeRemote(detailBehavior = { detailDto() }) { page }

        val outcome = DefaultCatalogRepository(remote).getBookDetail(BookId("9"))

        val value = (outcome as Outcome.Success).value
        assertEquals(listOf("9"), remote.detailCalls)
        assertEquals(BookId("9"), value.id)
        assertEquals("2020", value.year)
        assertEquals(1, value.copies.size)
        assertEquals(CopyStatusModel.Available, value.copies.single().status)
    }

    @Test
    fun `detail IOException is Network`() = runTest {
        val repository = DefaultCatalogRepository(FakeRemote(detailBehavior = { throw IOException("down") }) { page })

        assertEquals(Outcome.Failure(CatalogError.Network), repository.getBookDetail(BookId("9")))
    }

    @Test
    fun `detail SourceException is Source`() = runTest {
        val repository = DefaultCatalogRepository(FakeRemote(detailBehavior = { throw SourceException("bad") }) { page })

        assertEquals(Outcome.Failure(CatalogError.Source), repository.getBookDetail(BookId("9")))
    }

    @Test
    fun `detail NotFoundException is NotFound`() = runTest {
        val repository = DefaultCatalogRepository(FakeRemote(detailBehavior = { throw NotFoundException("gone") }) { page })

        assertEquals(Outcome.Failure(CatalogError.NotFound), repository.getBookDetail(BookId("9")))
    }

    @Test
    fun `detail cancellation is rethrown`() = runTest {
        val repository = DefaultCatalogRepository(
            FakeRemote(detailBehavior = { throw CancellationException("cancelled") }) { page },
        )

        assertFailsWith<CancellationException> { repository.getBookDetail(BookId("9")) }
    }
}
