package com.javiervav.librarycatalog.domain.repository

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.AuthorId
import com.javiervav.librarycatalog.domain.model.BookDetailModel
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.BookOrderModel
import com.javiervav.librarycatalog.domain.model.ChildrenFilterModel
import com.javiervav.librarycatalog.domain.model.ChildrenListModel
import com.javiervav.librarycatalog.domain.model.ComicFilterModel
import com.javiervav.librarycatalog.domain.model.ComicThemeModel
import com.javiervav.librarycatalog.domain.model.SearchPageModel
import com.javiervav.librarycatalog.domain.model.aBookDetailModel

/** Fake repository for tests. */
class FakeCatalogRepository : CatalogRepository {
    data class SearchCall(val query: String, val page: Int)

    data class BooksByAuthorCall(val authorId: AuthorId, val order: BookOrderModel, val page: Int)

    data class ComicsByThemeCall(
        val theme: ComicThemeModel,
        val filter: ComicFilterModel,
        val order: BookOrderModel,
        val page: Int,
    )

    data class ChildrenBooksCall(
        val list: ChildrenListModel,
        val filter: ChildrenFilterModel,
        val order: BookOrderModel,
        val page: Int,
    )

    var searchResult: Outcome<SearchPageModel, CatalogError> =
        Outcome.Success(SearchPageModel(books = emptyList(), hasMore = false, totalCount = 0))

    var bookDetailResult: Outcome<BookDetailModel, CatalogError> =
        Outcome.Success(aBookDetailModel())

    var booksByAuthorResult: Outcome<SearchPageModel, CatalogError> =
        Outcome.Success(SearchPageModel(books = emptyList(), hasMore = false, totalCount = 0))

    var comicsByThemeResult: Outcome<SearchPageModel, CatalogError> =
        Outcome.Success(SearchPageModel(books = emptyList(), hasMore = false, totalCount = 0))

    var childrenBooksResult: Outcome<SearchPageModel, CatalogError> =
        Outcome.Success(SearchPageModel(books = emptyList(), hasMore = false, totalCount = 0))

    private val _childrenBooksCalls = mutableListOf<ChildrenBooksCall>()
    val childrenBooksCalls: List<ChildrenBooksCall> get() = _childrenBooksCalls

    private val _comicsByThemeCalls = mutableListOf<ComicsByThemeCall>()
    val comicsByThemeCalls: List<ComicsByThemeCall> get() = _comicsByThemeCalls

    private val _booksByAuthorCalls = mutableListOf<BooksByAuthorCall>()
    val booksByAuthorCalls: List<BooksByAuthorCall> get() = _booksByAuthorCalls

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

    override suspend fun getBooksByAuthor(
        authorId: AuthorId,
        order: BookOrderModel,
        page: Int,
    ): Outcome<SearchPageModel, CatalogError> {
        _booksByAuthorCalls += BooksByAuthorCall(authorId, order, page)
        return booksByAuthorResult
    }

    override suspend fun getComicsByTheme(
        theme: ComicThemeModel,
        filter: ComicFilterModel,
        order: BookOrderModel,
        page: Int,
    ): Outcome<SearchPageModel, CatalogError> {
        _comicsByThemeCalls += ComicsByThemeCall(theme, filter, order, page)
        return comicsByThemeResult
    }

    override suspend fun getChildrenBooks(
        list: ChildrenListModel,
        filter: ChildrenFilterModel,
        order: BookOrderModel,
        page: Int,
    ): Outcome<SearchPageModel, CatalogError> {
        _childrenBooksCalls += ChildrenBooksCall(list, filter, order, page)
        return childrenBooksResult
    }
}
