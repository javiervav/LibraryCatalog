package com.javiervav.librarycatalog.presentation.booklist

sealed interface BookListUIEvent {
    data object LoadNextPage : BookListUIEvent

    data object RetryNextPage : BookListUIEvent

    data object Retry : BookListUIEvent

    data class ChangeOrder(val order: BookOrderUIModel) : BookListUIEvent

    /** The choices of the filter panel, all at once. */
    data class ApplyFilter(val filter: BookListFilterUIModel) : BookListUIEvent

    /** One criterion is removed from the applied filter. */
    data class RemoveFilter(val criterion: FilterCriterion) : BookListUIEvent

    /** Every criterion is removed, from the empty list. */
    data object ClearFilters : BookListUIEvent
}
