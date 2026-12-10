package com.javiervav.librarycatalog.presentation.favorites

sealed interface FavoritesUIEvent {
    /** Refresh icon of a card: check, check again or retry (one request per tap). */
    data class CheckAvailability(val id: String) : FavoritesUIEvent

    /** Heart of a card, or "Quitar de favoritos" (row 7). Instant, no confirmation. */
    data class Remove(val id: String) : FavoritesUIEvent
}
