package com.javiervav.librarycatalog.presentation.detail

import androidx.lifecycle.viewModelScope
import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.usecase.GetBookDetailUseCase
import com.javiervav.librarycatalog.presentation.mvi.MviViewModel
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = DetailViewModel.Factory::class)
class DetailViewModel @AssistedInject constructor(
    @Assisted private val bookId: BookId,
    private val getBookDetail: GetBookDetailUseCase,
) : MviViewModel<DetailUIState, DetailUIEvent, DetailMutation>(DetailUIState(), ::reduce) {

    /** The only job of the current load. */
    private var loadJob: Job? = null

    init {
        // The initial state is already Loading: no LoadStarted needed on creation.
        load()
    }

    override fun onEvent(event: DetailUIEvent) {
        when (event) {
            DetailUIEvent.Retry -> {
                // NotFound is retried too until F10, so it behaves as the former service error.
                val load = state.value.load
                if (load is DetailLoadUIState.Error || load == DetailLoadUIState.NotFound) {
                    mutate(DetailMutation.LoadStarted)
                    load()
                }
            }
            // Favorites are wired in the ViewModel step (F9).
            DetailUIEvent.AddFavorite, DetailUIEvent.RemoveFavorite -> Unit
        }
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            when (val outcome = getBookDetail(bookId)) {
                is Outcome.Success -> mutate(DetailMutation.Loaded(outcome.value))
                is Outcome.Failure -> mutate(DetailMutation.Failed(outcome.error))
            }
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(bookId: BookId): DetailViewModel
    }
}
