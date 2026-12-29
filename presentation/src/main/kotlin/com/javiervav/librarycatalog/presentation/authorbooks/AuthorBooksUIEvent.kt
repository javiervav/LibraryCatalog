package com.javiervav.librarycatalog.presentation.authorbooks

sealed interface AuthorBooksUIEvent {
    data object LoadNextPage : AuthorBooksUIEvent

    data object RetryNextPage : AuthorBooksUIEvent

    data object Retry : AuthorBooksUIEvent

    data class ChangeOrder(val order: BookOrderUIModel) : AuthorBooksUIEvent
}
