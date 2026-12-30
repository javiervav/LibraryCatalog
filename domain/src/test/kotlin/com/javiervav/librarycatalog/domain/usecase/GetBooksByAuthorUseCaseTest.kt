package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.AuthorId
import com.javiervav.librarycatalog.domain.model.BookOrderModel
import com.javiervav.librarycatalog.domain.model.SearchPageModel
import com.javiervav.librarycatalog.domain.model.aBookSummaryModel
import com.javiervav.librarycatalog.domain.repository.FakeCatalogRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class GetBooksByAuthorUseCaseTest {
    private val repository = FakeCatalogRepository()
    private val useCase = GetBooksByAuthorUseCase(repository)

    @Test
    fun `returns the page from the repository and forwards the arguments`() = runTest {
        val page = SearchPageModel(listOf(aBookSummaryModel()), hasMore = true, totalCount = 25)
        repository.booksByAuthorResult = Outcome.Success(page)

        val result = useCase(AuthorId("109788"), BookOrderModel.OLDEST_FIRST, 2)

        assertEquals(Outcome.Success(page), result)
        assertEquals(
            listOf(
                FakeCatalogRepository.BooksByAuthorCall(
                    AuthorId("109788"),
                    BookOrderModel.OLDEST_FIRST,
                    2,
                ),
            ),
            repository.booksByAuthorCalls,
        )
    }

    @Test
    fun `propagates repository failures`() = runTest {
        repository.booksByAuthorResult = Outcome.Failure(CatalogError.Network)

        val result = useCase(AuthorId("1"), BookOrderModel.NEWEST_FIRST, 0)

        assertEquals(Outcome.Failure(CatalogError.Network), result)
    }
}
