package com.javiervav.librarycatalog.domain.repository

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookDetailModel
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.SearchPageModel
import com.javiervav.librarycatalog.domain.model.aBookDetailModel

/** Fake repository for tests. */
class FakeCatalogRepository : CatalogRepository {
    data class SearchCall(val query: String, val page: Int)

    var searchResult: Outcome<SearchPageModel, CatalogError> =
        Outcome.Success(SearchPageModel(books = emptyList(), hasMore = false, totalCount = 0))

    var bookDetailResult: Outcome<BookDetailModel, CatalogError> =
        Outcome.Success(aBookDetailModel())

    private val _searchCalls = mutableListOf<SearchCall>()
    val searchCalls: List<SearchCall> get() = _searchCalls

    private val _bookDetailCalls = mutableListOf<BookId>()
    val bookDetailCalls: List<BookId> get() = _bookDetailCalls

    override suspend fun searchBooks(query: String, page: Int): Outcome<SearchPageModel, CatalogError> {
        _searchCalls += SearchCall(query, page)
        return searchResult
    }

    override suspend fun getBookDetail(id: BookId): Outcome<BookDetailModel, CatalogError> {
        _bookDetailCalls += id
        return bookDetailResult
    }
}
