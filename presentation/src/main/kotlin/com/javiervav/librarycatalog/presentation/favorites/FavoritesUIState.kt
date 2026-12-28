package com.javiervav.librarycatalog.presentation.favorites

import com.javiervav.librarycatalog.presentation.common.ErrorUIModel

/**
 * A favorite of the list (no authors, no year). Its class depends on the saved copies
 * (favoritos-cuadricula.md, section 4; ADR-040).
 */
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
    /** One block or no copies: it has its availability check. */
    data class SingleBlock(
        /** Null means "Sin ejemplares". */
        val group: ShelfMarkGroupUIModel?,
        val check: AvailabilityCheckUIModel,
    ) : FavoriteCopiesUIModel

    /** Two or more distinct blocks: first block, "y {moreCopies} más" and "Ver ficha". No check. */
    data class MultipleBlocks(
        val first: ShelfMarkGroupUIModel,
        /** At least 1: saved copies that are not in [first]. */
        val moreCopies: Int,
    ) : FavoriteCopiesUIModel
}

/** Identical copies (same call number and same room) shown as one block. */
data class ShelfMarkGroupUIModel(
    /** Null means "Signatura no indicada". */
    val callNumber: String?,
    /** Null means "Sala no indicada". */
    val location: String?,
    /** At least 1; the count is only spoken, if >= 2. */
    val copies: Int,
)

/**
 * States of the availability check (favoritos-cuadricula.md, section 3). Single-block rows only.
 */
sealed interface AvailabilityCheckUIModel {
    /** Initial state of every single-block row. */
    data object NotChecked : AvailabilityCheckUIModel

    /** The availability button becomes a progress indicator; taps are ignored. */
    data object Checking : AvailabilityCheckUIModel

    data object Available : AvailabilityCheckUIModel

    /** Also used when SingleBlock.group is null (no state of its own). */
    data object Unavailable : AvailabilityCheckUIModel

    /** No connection or the catalogue does not answer. */
    data class Failed(val error: ErrorUIModel) : AvailabilityCheckUIModel

    /** No availability button; "Ya no está" opens the detail. */
    data object NotInCatalog : AvailabilityCheckUIModel
}

sealed interface FavoritesUIState {
    /** Skeleton (favoritos-cuadricula.md, section 6) until the first value of the Flow. */
    data object Loading : FavoritesUIState

    data object Empty : FavoritesUIState

    /** Never empty; the count line is favorites.size. Manual order, new ones on top. */
    data class Content(val favorites: List<FavoriteUIModel>) : FavoritesUIState
}
