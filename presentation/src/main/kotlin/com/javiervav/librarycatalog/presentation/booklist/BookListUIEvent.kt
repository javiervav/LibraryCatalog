package com.javiervav.librarycatalog.presentation.booklist

sealed interface BookListUIEvent {
    data object LoadNextPage : BookListUIEvent

    data object RetryNextPage : BookListUIEvent

    data object Retry : BookListUIEvent

    data class ChangeOrder(val order: BookOrderUIModel) : BookListUIEvent
}
