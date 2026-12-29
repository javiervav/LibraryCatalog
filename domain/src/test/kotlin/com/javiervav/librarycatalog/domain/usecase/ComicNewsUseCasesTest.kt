package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.ComicNewsError
import com.javiervav.librarycatalog.domain.model.ComicNewsPageModel
import com.javiervav.librarycatalog.domain.model.ComicNewsStatusModel
import com.javiervav.librarycatalog.domain.model.aComicNewsBookModel
import com.javiervav.librarycatalog.domain.repository.FakeComicNewsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ComicNewsUseCasesTest {
    private val repository = FakeComicNewsRepository()

    @Test
    fun `observes the status of the repository`() = runTest {
        val status = ComicNewsStatusModel(hasUnseen = true, newCount = 2, totalCount = 83)
        repository.status.value = status

        assertEquals(status, ObserveComicNewsStatusUseCase(repository)().first())
    }

    @Test
    fun `forwards the check and returns its result`() = runTest {
        repository.checkForNewsResult = Outcome.Failure(ComicNewsError.Network)

        val result = CheckComicNewsUseCase(repository)()

        assertEquals(Outcome.Failure(ComicNewsError.Network), result)
        assertEquals(1, repository.checkForNewsCalls)
    }

    @Test
    fun `returns the page from the repository and forwards the page number`() = runTest {
        val page = ComicNewsPageModel(listOf(aComicNewsBookModel(isNew = true)), hasMore = true)
        repository.pageResult = Outcome.Success(page)

        val result = GetComicNewsPageUseCase(repository)(2)

        assertEquals(Outcome.Success(page), result)
        assertEquals(listOf(2), repository.pageCalls)
    }

    @Test
    fun `returns an empty page as success`() = runTest {
        val result = GetComicNewsPageUseCase(repository)(0)

        assertEquals(Outcome.Success(ComicNewsPageModel(emptyList(), hasMore = false)), result)
    }

    @Test
    fun `propagates page failures`() = runTest {
        val useCase = GetComicNewsPageUseCase(repository)

        repository.pageResult = Outcome.Failure(ComicNewsError.Source)
        assertEquals(Outcome.Failure(ComicNewsError.Source), useCase(0))

        repository.pageResult = Outcome.Failure(ComicNewsError.ListUnavailable)
        assertEquals(Outcome.Failure(ComicNewsError.ListUnavailable), useCase(0))
    }

    @Test
    fun `forwards mark all seen`() = runTest {
        MarkComicNewsSeenUseCase(repository)()

        assertEquals(1, repository.markAllSeenCalls)
    }
}
