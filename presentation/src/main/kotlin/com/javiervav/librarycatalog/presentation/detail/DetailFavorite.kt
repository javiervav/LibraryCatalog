package com.javiervav.librarycatalog.presentation.detail

/**
 * Pure UI decisions about the favorite heart and the design state 9 button (ui-models.md 5b.1,
 * 5b.6 and 5c.13), kept out of the composables so they can be unit tested.
 */

/**
 * Content: any known flag (no flicker). Error: only if it is a favorite (it can be removed, not
 * added). Loading and NotFound: never (NotFound has its own button).
 */
internal fun DetailUIState.showHeart(): Boolean = when (load) {
    is DetailLoadUIState.Content -> isFavorite != null
    is DetailLoadUIState.Error -> isFavorite == true
    DetailLoadUIState.Loading, DetailLoadUIState.NotFound -> false
}

/** Guard of RemoveFavorite in the ViewModel: a favorite, in any load state except Loading. */
internal fun DetailUIState.canRemoveFavorite(): Boolean =
    isFavorite == true && load != DetailLoadUIState.Loading

/**
 * Flag followed by the announcement of the heart. It stays known after removing on an error,
 * when the heart is no longer shown. null (silent) while loading and on NotFound.
 */
internal fun DetailUIState.announcedFavorite(): Boolean? = when (load) {
    is DetailLoadUIState.Content, is DetailLoadUIState.Error -> isFavorite
    DetailLoadUIState.Loading, DetailLoadUIState.NotFound -> null
}

/** "Quitar de favoritos" button of design state 9: only when the missing book is a favorite. */
internal fun DetailUIState.showRemoveButton(): Boolean =
    load is DetailLoadUIState.NotFound && isFavorite == true

/** Event of the heart: add and remove are different events, never a toggle (ADR-035). */
internal fun heartEvent(isFavorite: Boolean): DetailUIEvent =
    if (isFavorite) DetailUIEvent.RemoveFavorite else DetailUIEvent.AddFavorite

/**
 * Announcement after the favorite flag changes, or null when nothing must be announced: the
 * first known value and unchanged values are silent.
 */
internal fun favoriteAnnouncement(previous: Boolean?, current: Boolean?): FavoriteAnnouncement? = when {
    previous == null || current == null || previous == current -> null
    current -> FavoriteAnnouncement.Added
    else -> FavoriteAnnouncement.Removed
}

internal enum class FavoriteAnnouncement { Added, Removed }
