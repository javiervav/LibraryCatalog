package com.javiervav.librarycatalog.presentation.favorites

import com.javiervav.librarycatalog.presentation.common.ErrorUIModel

/** Card B3 (no authors, no year). Its class depends on the saved copies (design, sections 3 and 14; ADR-040). */
data class FavoriteUIModel(
    val id: String,
    val title: String, // full catalogue text; used by screen readers
    val shortTitle: String, // shortTitleOf(title); the visible title
    val copies: FavoriteCopiesUIModel,
    val coverIsbn: String?, // copied from FavoriteModel; null = no key
    val localCoverId: String?, // copied from FavoriteModel; non-null only if coverIsbn is null
)

/** A block = saved copies with the same call number and the same room. */
sealed interface FavoriteCopiesUIModel {
    /** One block or no copies: full B3 card with its availability check. */
    data class SingleBlock(
        /** Null means "Sin ejemplares en la Biblioteca…". */
        val group: ShelfMarkGroupUIModel?,
        val check: AvailabilityCheckUIModel,
    ) : FavoriteCopiesUIModel

    /** Two or more distinct blocks: first block, "y {moreCopies} ejemplares más" and the footer. No check. */
    data class MultipleBlocks(
        val first: ShelfMarkGroupUIModel,
        /** At least 1: saved copies that are not in [first]. */
        val moreCopies: Int,
    ) : FavoriteCopiesUIModel
}

/** Identical copies (same call number and same room) shown as one two-line block. */
data class ShelfMarkGroupUIModel(
    /** Null means "Signatura no indicada". */
    val callNumber: String?,
    /** Null means "Sala no indicada". */
    val location: String?,
    /** At least 1; "· {n} ejemplares" is shown only if >= 2. */
    val copies: Int,
)

/** Design table "Estados de la comprobación de disponibilidad". Single-block cards only. */
sealed interface AvailabilityCheckUIModel {
    /** Row 1. Initial state of every single-block card. */
    data object NotChecked : AvailabilityCheckUIModel

    /** Row 2. The refresh icon becomes a progress indicator; taps are ignored. */
    data object Checking : AvailabilityCheckUIModel

    /** Row 3. */
    data object Available : AvailabilityCheckUIModel

    /** Rows 4 and 8 (row 8 when SingleBlock.group is null; no state of its own). */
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
