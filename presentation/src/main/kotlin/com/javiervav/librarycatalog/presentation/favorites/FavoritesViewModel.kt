package com.javiervav.librarycatalog.presentation.favorites

import androidx.lifecycle.viewModelScope
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.usecase.CheckFavoriteAvailabilityUseCase
import com.javiervav.librarycatalog.domain.usecase.ObserveFavoritesUseCase
import com.javiervav.librarycatalog.domain.usecase.RemoveFavoriteUseCase
import com.javiervav.librarycatalog.presentation.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    observeFavorites: ObserveFavoritesUseCase,
    private val checkFavoriteAvailability: CheckFavoriteAvailabilityUseCase,
    private val removeFavorite: RemoveFavoriteUseCase,
) : MviViewModel<FavoritesUIState, FavoritesUIEvent, FavoritesMutation>(
    FavoritesUIState.Loading,
    ::reduce,
) {

    init {
        // No network request on creation (ADR-033): only the saved list is observed.
        viewModelScope.launch {
            observeFavorites().collect { mutate(FavoritesMutation.FavoritesLoaded(it)) }
        }
    }

    override fun onEvent(event: FavoritesUIEvent) {
        when (event) {
            is FavoritesUIEvent.CheckAvailability -> checkAvailability(event.id)
            is FavoritesUIEvent.Remove -> remove(event.id)
        }
    }

    private fun checkAvailability(id: String) {
        val card = (state.value as? FavoritesUIState.Content)
            ?.favorites?.firstOrNull { it.id == id } ?: return
        if (card.check == AvailabilityCheckUIModel.Checking ||
            card.check == AvailabilityCheckUIModel.NotInCatalog
        ) {
            return
        }
        val bookId = BookId(id)
        mutate(FavoritesMutation.CheckStarted(bookId))
        // One independent coroutine per check; removing the favorite does not cancel it
        // and the reducer ignores the result of an absent id.
        viewModelScope.launch {
            mutate(FavoritesMutation.CheckFinished(bookId, checkFavoriteAvailability(bookId)))
        }
    }

    private fun remove(id: String) {
        val present = (state.value as? FavoritesUIState.Content)?.favorites?.any { it.id == id } == true
        if (!present) return
        // The card disappears when the observed list emits.
        viewModelScope.launch { removeFavorite(BookId(id)) }
    }
}
