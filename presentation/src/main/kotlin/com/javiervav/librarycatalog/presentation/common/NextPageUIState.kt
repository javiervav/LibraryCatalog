package com.javiervav.librarycatalog.presentation.common

/** Loading of the pages after the first one, in the screens with a paged list. */
sealed interface NextPageUIState {
    data object Idle : NextPageUIState

    /** Design state 6. */
    data object Loading : NextPageUIState

    /** Design state 7. Same message for any error, so the error type is not kept. */
    data object Failed : NextPageUIState
}
