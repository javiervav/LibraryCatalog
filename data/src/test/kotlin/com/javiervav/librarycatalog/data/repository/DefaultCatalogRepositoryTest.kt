package com.javiervav.librarycatalog.data.repository

import com.javiervav.librarycatalog.data.datasource.remote.CatalogRemoteDataSource
import com.javiervav.librarycatalog.data.datasource.remote.SourceException
import com.javiervav.librarycatalog.data.model.BookDetailDto
import com.javiervav.librarycatalog.data.model.SearchPageDto
import com.javiervav.librarycatalog.data.model.SearchResultDto
import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.test.runTest

class DefaultCatalogRepositoryTest {

    private class FakeRemote(var behavior: () -> SearchPageDto) : CatalogRemoteDataSource {
        val calls = mutableListOf<Pair<String, Int>>()

        override suspend fun search(query: String, offset: Int): SearchPageDto {
            calls += query to offset
            return behavior()
        }

        override suspend fun getBookDetail(biblionumber: String): BookDetailDto =
            throw UnsupportedOperationException("Not used by the search tests")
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
}
