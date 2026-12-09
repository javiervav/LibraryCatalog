package com.javiervav.librarycatalog.presentation.detail

sealed interface DetailUIEvent {
    /** "Reintentar" on design states 5 and 6. */
    data object Retry : DetailUIEvent
}
