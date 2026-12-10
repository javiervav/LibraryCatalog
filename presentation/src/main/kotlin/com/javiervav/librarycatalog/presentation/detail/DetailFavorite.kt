package com.javiervav.librarycatalog.presentation.detail

/**
 * Pure UI decisions about the favorite heart and the design state 9 button (ui-models.md 5b.1
 * and 5b.6), kept out of the composables so they can be unit tested.
 */

/** The heart is shown only with a loaded detail and a known favorite flag (no flicker). */
internal fun DetailUIState.showHeart(): Boolean =
    load is DetailLoadUIState.Content && isFavorite != null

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
