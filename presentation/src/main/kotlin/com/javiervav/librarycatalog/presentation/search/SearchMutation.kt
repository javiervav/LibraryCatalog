package com.javiervav.librarycatalog.presentation.search

import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.SearchPageModel

sealed interface SearchMutation {
    data class SearchStarted(val query: String) : SearchMutation

    data class FirstPageLoaded(val query: String, val page: SearchPageModel) : SearchMutation

    data class FirstPageFailed(val query: String, val error: CatalogError) : SearchMutation

    data object NextPageStarted : SearchMutation

    data class NextPageLoaded(val page: SearchPageModel) : SearchMutation

    data object NextPageFailed : SearchMutation

    data object SearchCleared : SearchMutation
}
