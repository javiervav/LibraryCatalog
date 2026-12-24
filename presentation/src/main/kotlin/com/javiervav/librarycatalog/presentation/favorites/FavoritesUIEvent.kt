package com.javiervav.librarycatalog.presentation.favorites

sealed interface FavoritesUIEvent {
    /** Refresh icon of a card: check, check again or retry (one request per tap). */
    data class CheckAvailability(val id: String) : FavoritesUIEvent

    /** Heart of a card, or "Quitar de favoritos" (row 7). Instant, no confirmation. */
    data class Remove(val id: String) : FavoritesUIEvent

    /**
     * ADR-056: full list as shown, top first. Sent once when the move mode ends with "Listo" or
     * back and the order changed, or once per TalkBack move action. Never on "Cancelar" (X).
     */
    data class Reorder(val orderedIds: List<String>) : FavoritesUIEvent
}
