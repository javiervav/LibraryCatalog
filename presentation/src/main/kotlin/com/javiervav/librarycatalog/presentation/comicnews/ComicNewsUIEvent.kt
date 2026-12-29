package com.javiervav.librarycatalog.presentation.comicnews

sealed interface ComicNewsUIEvent {
    /** Each time the screen enters the composition. */
    data object Shown : ComicNewsUIEvent

    /** Sent by the UI when 5 books or fewer are left to see (ADR-014). */
    data object LoadNextPage : ComicNewsUIEvent

    /** "Reintentar" at the end of the grid (design state 6). */
    data object RetryNextPage : ComicNewsUIEvent

    /** "Reintentar" on a full-screen error (design states 7 and 8). */
    data object Retry : ComicNewsUIEvent
}
