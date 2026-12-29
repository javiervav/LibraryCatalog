package com.javiervav.librarycatalog.presentation.authorbooks

import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookOrderModel
import com.javiervav.librarycatalog.domain.model.SearchPageModel

sealed interface AuthorBooksMutation {
    data object LoadStarted : AuthorBooksMutation

    data class FirstPageLoaded(val page: SearchPageModel) : AuthorBooksMutation

    data class FirstPageFailed(val error: CatalogError) : AuthorBooksMutation

    data object NextPageStarted : AuthorBooksMutation

    data class NextPageLoaded(val page: SearchPageModel) : AuthorBooksMutation

    data object NextPageFailed : AuthorBooksMutation

    data class OrderChanged(val order: BookOrderModel) : AuthorBooksMutation
}
