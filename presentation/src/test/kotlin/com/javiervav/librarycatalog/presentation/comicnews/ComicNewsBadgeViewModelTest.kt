package com.javiervav.librarycatalog.presentation.comicnews

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.ComicNewsError
import com.javiervav.librarycatalog.domain.model.ComicNewsStatusModel
import com.javiervav.librarycatalog.domain.repository.FakeComicNewsRepository
import com.javiervav.librarycatalog.domain.usecase.CheckComicNewsUseCase
import com.javiervav.librarycatalog.domain.usecase.ObserveComicNewsStatusUseCase
import com.javiervav.librarycatalog.presentation.MainDispatcherRule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Rule

class ComicNewsBadgeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeComicNewsRepository()

    private fun viewModel() = ComicNewsBadgeViewModel(
        CheckComicNewsUseCase(repository),
        ObserveComicNewsStatusUseCase(repository),
    )

    private fun status(hasUnseen: Boolean) =
        ComicNewsStatusModel(hasUnseen = hasUnseen, newCount = 0, totalCount = null)

    @Test
    fun `creation runs the daily check once`() {
        viewModel()

        assertEquals(1, repository.checkForNewsCalls)
    }

    @Test
    fun `hasUnseen follows the saved status`() {
        val viewModel = viewModel()
        assertFalse(viewModel.hasUnseen.value)

        repository.status.value = status(hasUnseen = true)
        assertTrue(viewModel.hasUnseen.value)

        repository.status.value = status(hasUnseen = false)
        assertFalse(viewModel.hasUnseen.value)
    }

    @Test
    fun `a failed daily check is not seen`() {
        repository.checkForNewsResult = Outcome.Failure(ComicNewsError.Network)
        repository.status.value = status(hasUnseen = true)

        val viewModel = viewModel()

        assertTrue(viewModel.hasUnseen.value)
    }
}
