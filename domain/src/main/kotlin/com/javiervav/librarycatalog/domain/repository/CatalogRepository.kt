package com.javiervav.librarycatalog.domain.repository

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookDetailModel
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.SearchPageModel

/** Single entry point to the catalogue data. Implemented in :data. */
interface CatalogRepository {
    /** page is 0-based. Main-safe. */
    suspend fun searchBooks(query: String, page: Int): Outcome<SearchPageModel, CatalogError>

    /** Main-safe. */
    suspend fun getBookDetail(id: BookId): Outcome<BookDetailModel, CatalogError>
}
