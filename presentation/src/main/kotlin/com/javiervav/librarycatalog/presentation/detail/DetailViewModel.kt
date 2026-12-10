package com.javiervav.librarycatalog.presentation.detail

import androidx.lifecycle.viewModelScope
import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.model.BookDetailModel
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.usecase.AddFavoriteUseCase
import com.javiervav.librarycatalog.domain.usecase.GetBookDetailUseCase
import com.javiervav.librarycatalog.domain.usecase.ObserveIsFavoriteUseCase
import com.javiervav.librarycatalog.domain.usecase.RemoveFavoriteUseCase
import com.javiervav.librarycatalog.presentation.mvi.MviViewModel
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel(assistedFactory = DetailViewModel.Factory::class)
class DetailViewModel @AssistedInject constructor(
    @Assisted private val bookId: BookId,
    private val getBookDetail: GetBookDetailUseCase,
    observeIsFavorite: ObserveIsFavoriteUseCase,
    private val addFavorite: AddFavoriteUseCase,
    private val removeFavorite: RemoveFavoriteUseCase,
) : MviViewModel<DetailUIState, DetailUIEvent, DetailMutation>(DetailUIState(), ::reduce) {

    /** The only job of the current load. */
    private var loadJob: Job? = null

    /**
     * Last detail loaded with success: input of AddFavoriteUseCase (ADR-033: adding makes
     * no request). Not screen state: the UI never sees it and the reducer never reads it.
     */
    private var loadedBook: BookDetailModel? = null

    init {
        // Always observed, also while loading or with NotFound (the flow is independent).
        viewModelScope.launch {
            observeIsFavorite(bookId).collect { mutate(DetailMutation.FavoriteChanged(it)) }
        }
        // The initial state is already Loading: no LoadStarted needed on creation.
        load()
    }

    override fun onEvent(event: DetailUIEvent) {
        when (event) {
            DetailUIEvent.Retry -> {
                if (state.value.load is DetailLoadUIState.Error) {
                    mutate(DetailMutation.LoadStarted)
                    load()
                }
            }
            DetailUIEvent.AddFavorite -> {
                val current = state.value
                val book = loadedBook
                if (current.load is DetailLoadUIState.Content && current.isFavorite == false && book != null) {
                    // No optimistic state: the icon changes when the observed flow emits (ADR-035).
                    // NonCancellable: leaving the screen right after the tap must not cut the write.
                    viewModelScope.launch { withContext(NonCancellable) { addFavorite(book) } }
                }
            }
            DetailUIEvent.RemoveFavorite -> {
                val current = state.value
                val removable = current.load is DetailLoadUIState.Content ||
                    current.load == DetailLoadUIState.NotFound
                if (current.isFavorite == true && removable) {
                    viewModelScope.launch { withContext(NonCancellable) { removeFavorite(bookId) } }
                }
            }
        }
    }

    private fun load() {
        loadJob?.cancel()
        loadedBook = null
        loadJob = viewModelScope.launch {
            when (val outcome = getBookDetail(bookId)) {
                is Outcome.Success -> {
                    loadedBook = outcome.value
                    mutate(DetailMutation.Loaded(outcome.value))
                }
                is Outcome.Failure -> mutate(DetailMutation.Failed(outcome.error))
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(bookId: BookId): DetailViewModel
    }
}
