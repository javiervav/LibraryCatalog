package com.javiervav.librarycatalog.presentation.favorites

internal fun reduce(state: FavoritesUIState, mutation: FavoritesMutation): FavoritesUIState =
    when (mutation) {
        is FavoritesMutation.FavoritesLoaded -> {
            if (mutation.favorites.isEmpty()) {
                FavoritesUIState.Empty
            } else {
                val previous = (state as? FavoritesUIState.Content)
                    ?.favorites.orEmpty().associate { it.id to it.check }
                FavoritesUIState.Content(
                    mutation.favorites.map {
                        it.toUIModel(check = previous[it.id.value] ?: AvailabilityCheckUIModel.NotChecked)
                    },
                )
            }
        }
        is FavoritesMutation.CheckStarted ->
            state.withCheck(mutation.id.value) { AvailabilityCheckUIModel.Checking }
        is FavoritesMutation.CheckFinished ->
            state.withCheck(mutation.id.value) { mutation.result.toCheckUIModel() }
    }

/** Replaces the check of the card with [id]; any other state or absent id is returned unchanged. */
private fun FavoritesUIState.withCheck(
    id: String,
    newCheck: () -> AvailabilityCheckUIModel,
): FavoritesUIState {
    if (this !is FavoritesUIState.Content || favorites.none { it.id == id }) return this
    return copy(favorites = favorites.map { if (it.id == id) it.copy(check = newCheck()) else it })
}
