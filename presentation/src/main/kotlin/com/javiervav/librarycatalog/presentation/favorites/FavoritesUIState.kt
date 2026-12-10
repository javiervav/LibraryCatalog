package com.javiervav.librarycatalog.presentation.favorites

import com.javiervav.librarycatalog.presentation.common.ErrorUIModel

/** Card B3: no authors and no year (design, 2026-12-09). */
data class FavoriteUIModel(
    val id: String,
    val title: String,
    /** Empty means "Sin ejemplares en la Biblioteca…". */
    val shelfMarks: List<ShelfMarkGroupUIModel>,
    val check: AvailabilityCheckUIModel,
)

/** Identical copies (same call number and same room) shown as one two-line block. */
data class ShelfMarkGroupUIModel(
    /** Null means "Signatura no indicada". */
    val callNumber: String?,
    /** Null means "Sala no indicada". */
    val location: String?,
    /** At least 1; "· {n} ejemplares" is shown only if >= 2. */
    val copies: Int,
)

/** Design table "Estados de la comprobación de disponibilidad". */
sealed interface AvailabilityCheckUIModel {
    /** Row 1. Initial state of every favorite. */
    data object NotChecked : AvailabilityCheckUIModel

    /** Row 2. The refresh icon becomes a progress indicator; taps are ignored. */
    data object Checking : AvailabilityCheckUIModel

    /** Row 3. */
    data object Available : AvailabilityCheckUIModel

    /** Rows 4 and 8 (row 8 when shelfMarks is empty; no state of its own). */
    data object Unavailable : AvailabilityCheckUIModel

    /** Rows 5 and 6. */
    data class Failed(val error: ErrorUIModel) : AvailabilityCheckUIModel

    /** Row 7. No refresh icon; "Quitar de favoritos" button. */
    data object NotInCatalog : AvailabilityCheckUIModel
}

sealed interface FavoritesUIState {
    /** Design state 2 (skeleton) until the first value of the Flow. */
    data object Loading : FavoritesUIState

    /** Design state 3. */
    data object Empty : FavoritesUIState

    /** Design state 1. Never empty; the count line is favorites.size. Most recent first. */
    data class Content(val favorites: List<FavoriteUIModel>) : FavoritesUIState
}
