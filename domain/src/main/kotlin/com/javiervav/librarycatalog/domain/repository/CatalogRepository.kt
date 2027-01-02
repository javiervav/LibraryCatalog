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

/** Single entry point to the catalogue data. Implemented in :data. */
interface CatalogRepository {
    /** page is 0-based. Main-safe. */
    suspend fun searchBooks(query: String, page: Int): Outcome<SearchPageModel, CatalogError>

    /** Main-safe. */
    suspend fun getBookDetail(id: BookId): Outcome<BookDetailModel, CatalogError>

    /**
     * All the books of [authorId] at González Garcés. page is 0-based. Main-safe. totalCount is the announced
     * total, or null: only an estimate, it can be higher than the rows the OPAC returns.
     * Never fails with CatalogError.NotFound.
     */
    suspend fun getBooksByAuthor(authorId: AuthorId, order: BookOrderModel, page: Int): Outcome<SearchPageModel, CatalogError>

    /**
     * Comics of [theme] at González Garcés, narrowed by [filter]. page is 0-based. Main-safe.
     * totalCount is the announced total, or null. Never fails with CatalogError.NotFound.
     */
    suspend fun getComicsByTheme(
        theme: ComicThemeModel,
        filter: ComicFilterModel,
        order: BookOrderModel,
        page: Int,
    ): Outcome<SearchPageModel, CatalogError>

    /**
     * Loanable books from 0 to 13 at González Garcés. page is 0-based. Main-safe. Never fails with
     * CatalogError.NotFound. [ChildrenFilterModel.age] UP_TO_5 requires a list whose includesUpTo5
     * is true (IllegalArgumentException).
     */
    suspend fun getChildrenBooks(
        list: ChildrenListModel,
        filter: ChildrenFilterModel,
        order: BookOrderModel,
        page: Int,
    ): Outcome<SearchPageModel, CatalogError>
}
