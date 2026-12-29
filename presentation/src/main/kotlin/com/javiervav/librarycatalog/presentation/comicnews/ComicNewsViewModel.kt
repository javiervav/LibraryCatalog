package com.javiervav.librarycatalog.presentation.comicnews

import androidx.lifecycle.viewModelScope
import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.usecase.GetComicNewsPageUseCase
import com.javiervav.librarycatalog.domain.usecase.MarkComicNewsSeenUseCase
import com.javiervav.librarycatalog.domain.usecase.ObserveComicNewsStatusUseCase
import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import com.javiervav.librarycatalog.presentation.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Comic news screen. It is created when the tab is first entered, so asking for the first page
 * here follows from a user action.
 */
@HiltViewModel
class ComicNewsViewModel @Inject constructor(
    observeStatus: ObserveComicNewsStatusUseCase,
    private val getPage: GetComicNewsPageUseCase,
    private val markSeen: MarkComicNewsSeenUseCase,
) : MviViewModel<ComicNewsUIState, ComicNewsUIEvent, ComicNewsMutation>(ComicNewsUIState(), ::reduce) {

    init {
        viewModelScope.launch {
            observeStatus().collect { mutate(ComicNewsMutation.StatusChanged(it)) }
        }
        loadFirstPage()
    }

    override fun onEvent(event: ComicNewsUIEvent) {
        when (event) {
            ComicNewsUIEvent.Shown -> onShown()
            ComicNewsUIEvent.LoadNextPage -> loadNextPage()
            ComicNewsUIEvent.RetryNextPage -> {
                val content = state.value.content as? ComicNewsContentUIState.Books
                if (content?.nextPage == NextPageUIState.Failed) loadNextPage(allowFailed = true)
            }
            ComicNewsUIEvent.Retry -> if (state.value.content is ComicNewsContentUIState.Error) {
                mutate(ComicNewsMutation.LoadStarted)
                loadFirstPage()
            }
        }
    }

    private fun loadFirstPage() {
        viewModelScope.launch {
            when (val outcome = getPage(0)) {
                is Outcome.Success -> {
                    mutate(ComicNewsMutation.FirstPageLoaded(outcome.value))
                    markAllSeen()
                }
                is Outcome.Failure -> mutate(ComicNewsMutation.FirstPageFailed(outcome.error))
            }
        }
    }

    private fun loadNextPage(allowFailed: Boolean = false) {
        val current = state.value.content as? ComicNewsContentUIState.Books ?: return
        val allowed = current.nextPage == NextPageUIState.Idle ||
            (allowFailed && current.nextPage == NextPageUIState.Failed)
        if (!current.hasMore || !allowed) return
        mutate(ComicNewsMutation.NextPageStarted)
        viewModelScope.launch {
            when (val outcome = getPage(current.lastLoadedPage + 1)) {
                is Outcome.Success -> {
                    mutate(ComicNewsMutation.NextPageLoaded(outcome.value))
                    markAllSeen()
                }
                is Outcome.Failure -> mutate(ComicNewsMutation.NextPageFailed)
            }
        }
    }

    /** The daily check may end after the list was loaded, leaving books still unseen. */
    private fun onShown() {
        val content = state.value.content
        val loaded = content is ComicNewsContentUIState.Books ||
            content == ComicNewsContentUIState.Empty
        if (loaded) viewModelScope.launch { markAllSeen() }
    }

    /** NonCancellable: leaving the screen right after the load must not cut the write. */
    private suspend fun markAllSeen() {
        withContext(NonCancellable) { markSeen() }
    }
}
