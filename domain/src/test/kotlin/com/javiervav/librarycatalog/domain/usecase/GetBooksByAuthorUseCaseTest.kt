package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.AuthorId
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.SearchPageModel
import com.javiervav.librarycatalog.domain.model.aBookSummaryModel
import com.javiervav.librarycatalog.domain.repository.FakeCatalogRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class GetBooksByAuthorUseCaseTest {
    private val repository = FakeCatalogRepository()
    private val useCase = GetBooksByAuthorUseCase(repository)

    @Test
    fun `returns the page from the repository and forwards the arguments`() = runTest {
        val page = SearchPageModel(listOf(aBookSummaryModel()), hasMore = true, totalCount = 25)
        repository.booksByAuthorResult = Outcome.Success(page)

        val result = useCase(AuthorId("109788"), BookId("7"), 2)

        assertEquals(Outcome.Success(page), result)
        assertEquals(
            listOf(FakeCatalogRepository.BooksByAuthorCall(AuthorId("109788"), BookId("7"), 2)),
            repository.booksByAuthorCalls,
        )
    }

    @Test
    fun `propagates repository failures`() = runTest {
        repository.booksByAuthorResult = Outcome.Failure(CatalogError.Network)

        val result = useCase(AuthorId("1"), BookId("7"), 0)

        assertEquals(Outcome.Failure(CatalogError.Network), result)
    }
}
