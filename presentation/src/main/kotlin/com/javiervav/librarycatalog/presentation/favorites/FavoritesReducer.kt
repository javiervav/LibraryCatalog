package com.javiervav.librarycatalog.presentation.favorites

internal fun reduce(state: FavoritesUIState, mutation: FavoritesMutation): FavoritesUIState =
    when (mutation) {
        is FavoritesMutation.FavoritesLoaded -> {
            if (mutation.favorites.isEmpty()) {
                FavoritesUIState.Empty
            } else {
                val previous = (state as? FavoritesUIState.Content)
                    ?.favorites.orEmpty().mapNotNull { card ->
                        (card.copies as? FavoriteCopiesUIModel.SingleBlock)?.let { card.id to it.check }
                    }.toMap()
                // The previous check survives only if the old card was single-block; if the new card is
                // multiple-block it is not used (ADR-040).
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
            state.withCheck(
                id = mutation.id.value,
                onlyIf = { it == AvailabilityCheckUIModel.Checking },
            ) { mutation.result.toCheckUIModel() }
    }

/**
 * Replaces the check of the single-block card with [id] when [onlyIf] accepts its current check.
 * Any other state, an absent id or a multiple-block card is returned unchanged (ADR-040).
 */
private fun FavoritesUIState.withCheck(
    id: String,
    onlyIf: (AvailabilityCheckUIModel) -> Boolean = { true },
    newCheck: () -> AvailabilityCheckUIModel,
): FavoritesUIState {
    if (this !is FavoritesUIState.Content) return this
    return copy(
        favorites = favorites.map { card ->
            val copies = card.copies
            if (card.id == id && copies is FavoriteCopiesUIModel.SingleBlock && onlyIf(copies.check)) {
                card.copy(copies = copies.copy(check = newCheck()))
            } else {
                card
            }
        },
    )
}
