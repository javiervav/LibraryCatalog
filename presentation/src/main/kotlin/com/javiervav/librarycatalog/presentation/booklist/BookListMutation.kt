package com.javiervav.librarycatalog.presentation.booklist

import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookOrderModel
import com.javiervav.librarycatalog.domain.model.SearchPageModel

sealed interface BookListMutation {
    data object LoadStarted : BookListMutation

    data class FirstPageLoaded(val page: SearchPageModel) : BookListMutation

    data class FirstPageFailed(val error: CatalogError) : BookListMutation

    data object NextPageStarted : BookListMutation

    data class NextPageLoaded(val page: SearchPageModel) : BookListMutation

    data object NextPageFailed : BookListMutation

    data class OrderChanged(val order: BookOrderModel) : BookListMutation

    data class FilterChanged(val filter: BookListFilterUIModel) : BookListMutation
}
