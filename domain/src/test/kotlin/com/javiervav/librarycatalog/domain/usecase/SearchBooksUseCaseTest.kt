package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.SearchPageModel
import com.javiervav.librarycatalog.domain.model.aBookSummaryModel
import com.javiervav.librarycatalog.domain.repository.FakeCatalogRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SearchBooksUseCaseTest {
    private val repository = FakeCatalogRepository()
    private val useCase = SearchBooksUseCase(repository)

    @Test
    fun `returns the page from the repository and forwards query and page`() = runTest {
        val page = SearchPageModel(listOf(aBookSummaryModel()), hasMore = true, totalCount = 25)
        repository.searchResult = Outcome.Success(page)

        val result = useCase("rushdie", 2)

        assertEquals(Outcome.Success(page), result)
        assertEquals(listOf(FakeCatalogRepository.SearchCall("rushdie", 2)), repository.searchCalls)
    }

    @Test
    fun `returns an empty page as success`() = runTest {
        val result = useCase("nothing", 0)

        assertEquals(Outcome.Success(SearchPageModel(emptyList(), hasMore = false, totalCount = 0)), result)
    }

    @Test
    fun `propagates repository failures`() = runTest {
        repository.searchResult = Outcome.Failure(CatalogError.Network)
        assertEquals(Outcome.Failure(CatalogError.Network), useCase("a", 0))

        repository.searchResult = Outcome.Failure(CatalogError.Source)
        assertEquals(Outcome.Failure(CatalogError.Source), useCase("a", 0))
    }
}
