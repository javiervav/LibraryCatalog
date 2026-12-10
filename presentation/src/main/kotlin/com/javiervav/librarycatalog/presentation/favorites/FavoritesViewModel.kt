package com.javiervav.librarycatalog.presentation.favorites

import androidx.lifecycle.viewModelScope
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.usecase.CheckFavoriteAvailabilityUseCase
import com.javiervav.librarycatalog.domain.usecase.ObserveFavoritesUseCase
import com.javiervav.librarycatalog.domain.usecase.RemoveFavoriteUseCase
import com.javiervav.librarycatalog.domain.usecase.ReorderFavoritesUseCase
import com.javiervav.librarycatalog.presentation.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    observeFavorites: ObserveFavoritesUseCase,
    private val checkFavoriteAvailability: CheckFavoriteAvailabilityUseCase,
    private val removeFavorite: RemoveFavoriteUseCase,
    private val reorderFavorites: ReorderFavoritesUseCase,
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
            is FavoritesUIEvent.Reorder -> reorder(event.orderedIds)
        }
    }

    private fun checkAvailability(id: String) {
        val card = (state.value as? FavoritesUIState.Content)
            ?.favorites?.firstOrNull { it.id == id } ?: return
        // A multiple-block card has no check (ADR-040): the UI never sends this, so it is only a guard.
        val copies = card.copies as? FavoriteCopiesUIModel.SingleBlock ?: return
        if (copies.check == AvailabilityCheckUIModel.Checking ||
            copies.check == AvailabilityCheckUIModel.NotInCatalog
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

    private fun reorder(orderedIds: List<String>) {
        val favorites = (state.value as? FavoritesUIState.Content)?.favorites ?: return
        if (favorites.arrangedBy(orderedIds).map { it.id } == favorites.map { it.id }) return
        // No mutation: the order changes when the observed list emits (ADR-035).
        // NonCancellable: leaving the screen right after the drop must not cut the write.
        viewModelScope.launch { withContext(NonCancellable) { reorderFavorites(orderedIds.map(::BookId)) } }
    }
}
