package com.javiervav.librarycatalog.presentation.authorbooks

import androidx.lifecycle.viewModelScope
import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.model.AuthorId
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.usecase.GetBooksByAuthorUseCase
import com.javiervav.librarycatalog.presentation.common.NextPageUIState
import com.javiervav.librarycatalog.presentation.mvi.MviViewModel
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = AuthorBooksViewModel.Factory::class)
class AuthorBooksViewModel @AssistedInject constructor(
    @Assisted private val authorId: AuthorId,
    /** The book the user comes from: it is not listed. */
    @Assisted private val excluded: BookId,
    private val getBooksByAuthor: GetBooksByAuthorUseCase,
) : MviViewModel<AuthorBooksUIState, AuthorBooksUIEvent, AuthorBooksMutation>(AuthorBooksUIState.Loading, ::reduce) {

    /** The only job of the list: first page or any later page. */
    private var loadJob: Job? = null

    init {
        // The initial state is already Loading: no LoadStarted needed on creation.
        loadFirstPage()
    }

    override fun onEvent(event: AuthorBooksUIEvent) {
        when (event) {
            AuthorBooksUIEvent.LoadNextPage -> loadNextPage()
            AuthorBooksUIEvent.RetryNextPage -> {
                if ((state.value as? AuthorBooksUIState.Books)?.nextPage == NextPageUIState.Failed) {
                    loadNextPage(allowFailed = true)
                }
            }
            AuthorBooksUIEvent.Retry -> {
                if (state.value is AuthorBooksUIState.Error) {
                    mutate(AuthorBooksMutation.LoadStarted)
                    loadFirstPage()
                }
            }
        }
    }

    private fun loadFirstPage() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            when (val outcome = getBooksByAuthor(authorId, excluded, page = 0)) {
                is Outcome.Success -> mutate(AuthorBooksMutation.FirstPageLoaded(outcome.value))
                is Outcome.Failure -> mutate(AuthorBooksMutation.FirstPageFailed(outcome.error))
            }
        }
    }

    private fun loadNextPage(allowFailed: Boolean = false) {
        val current = state.value as? AuthorBooksUIState.Books ?: return
        val allowed = current.nextPage == NextPageUIState.Idle ||
            (allowFailed && current.nextPage == NextPageUIState.Failed)
        if (!current.hasMore || !allowed) return
        mutate(AuthorBooksMutation.NextPageStarted)
        loadJob = viewModelScope.launch {
            when (val outcome = getBooksByAuthor(authorId, excluded, current.lastLoadedPage + 1)) {
                is Outcome.Success -> mutate(AuthorBooksMutation.NextPageLoaded(outcome.value))
                is Outcome.Failure -> mutate(AuthorBooksMutation.NextPageFailed)
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(authorId: AuthorId, excluded: BookId): AuthorBooksViewModel
    }
}
