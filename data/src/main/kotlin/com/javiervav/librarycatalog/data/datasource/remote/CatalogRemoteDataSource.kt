package com.javiervav.librarycatalog.data.datasource.remote

import com.javiervav.librarycatalog.data.model.BookDetailDto
import com.javiervav.librarycatalog.data.model.SearchPageDto

internal interface CatalogRemoteDataSource {
    /**
     * Throws IOException (network) or SourceException (HTTP not 2xx, unexpected HTML). A 3xx to
     * `opac-detail.pl` (single result) is turned into a one-element page (ADR-030).
     */
    suspend fun search(query: String, offset: Int): SearchPageDto

    /**
     * Same request, parser, single-result handling (ADR-030) and errors as [search], with q=an:{authorityId}
     * and sort_by={sortBy}.
     */
    suspend fun searchByAuthor(authorityId: String, sortBy: String, offset: Int): SearchPageDto

    /**
     * A theme list, of comics or for children. Same parser, single-result handling (ADR-030) and
     * errors as [search]. Only the URL differs, see [themeSearchUrl].
     */
    suspend fun searchByTheme(request: ThemeSearchRequest): SearchPageDto

    /** Throws IOException (network) or SourceException (HTTP not 2xx, any 3xx included, unexpected HTML). */
    suspend fun getBookDetail(biblionumber: String): BookDetailDto
}
