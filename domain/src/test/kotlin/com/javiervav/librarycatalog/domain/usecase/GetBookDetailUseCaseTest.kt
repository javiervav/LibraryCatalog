package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.aBookDetailModel
import com.javiervav.librarycatalog.domain.repository.FakeCatalogRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class GetBookDetailUseCaseTest {
    private val repository = FakeCatalogRepository()
    private val useCase = GetBookDetailUseCase(repository)

    @Test
    fun `returns the detail from the repository and forwards the id`() = runTest {
        val detail = aBookDetailModel(id = BookId("42"), title = "Quichotte")
        repository.bookDetailResult = Outcome.Success(detail)

        val result = useCase(BookId("42"))

        assertEquals(Outcome.Success(detail), result)
        assertEquals(listOf(BookId("42")), repository.bookDetailCalls)
    }

    @Test
    fun `returns a detail without copies as success`() = runTest {
        val detail = aBookDetailModel(copies = emptyList())
        repository.bookDetailResult = Outcome.Success(detail)

        assertEquals(Outcome.Success(detail), useCase(BookId("1")))
    }

    @Test
    fun `propagates repository failures`() = runTest {
        repository.bookDetailResult = Outcome.Failure(CatalogError.Network)
        assertEquals(Outcome.Failure(CatalogError.Network), useCase(BookId("1")))

        repository.bookDetailResult = Outcome.Failure(CatalogError.Source)
        assertEquals(Outcome.Failure(CatalogError.Source), useCase(BookId("1")))
    }
}
