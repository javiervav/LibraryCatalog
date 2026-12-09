package com.javiervav.librarycatalog.domain.repository

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.SearchPageModel

/** Fake repository for tests. Search only for now. */
class FakeCatalogRepository : CatalogRepository {
    data class SearchCall(val query: String, val page: Int)

    var searchResult: Outcome<SearchPageModel, CatalogError> =
        Outcome.Success(SearchPageModel(books = emptyList(), hasMore = false, totalCount = 0))

    private val _searchCalls = mutableListOf<SearchCall>()
    val searchCalls: List<SearchCall> get() = _searchCalls

    override suspend fun searchBooks(query: String, page: Int): Outcome<SearchPageModel, CatalogError> {
        _searchCalls += SearchCall(query, page)
        return searchResult
    }
}
