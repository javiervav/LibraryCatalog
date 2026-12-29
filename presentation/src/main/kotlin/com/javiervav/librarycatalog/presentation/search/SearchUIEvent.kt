package com.javiervav.librarycatalog.presentation.search

sealed interface SearchUIEvent {
    /** Search button or keyboard "Search" action. Carries the text of the field (ADR-024). */
    data class Search(val query: String) : SearchUIEvent

    /** Sent by the UI when the last visible item is 5 or fewer from the end (ADR-014). */
    data object LoadNextPage : SearchUIEvent

    /** "Reintentar" at the end of the list (design state 7). */
    data object RetryNextPage : SearchUIEvent

    /** "Reintentar" on a full-screen error (design states 9 and 10). */
    data object Retry : SearchUIEvent

    /** Clear button (X) of the field: back to the initial state. The UI clears the text (ADR-024). */
    data object ClearSearch : SearchUIEvent
}
