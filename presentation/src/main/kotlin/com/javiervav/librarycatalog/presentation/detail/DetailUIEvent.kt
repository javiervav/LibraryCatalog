package com.javiervav.librarycatalog.presentation.detail

sealed interface DetailUIEvent {
    /** "Reintentar" on design states 5 and 6. */
    data object Retry : DetailUIEvent

    /** Heart while the book is not a favorite (design state 1). */
    data object AddFavorite : DetailUIEvent

    /** Heart while the book is a favorite, or "Quitar de favoritos" (design state 9). */
    data object RemoveFavorite : DetailUIEvent
}
