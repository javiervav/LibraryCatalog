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
     * Same request, parser and errors as [search], with q=an:{authorityId}. If the OPAC redirects to the detail
     * of [excludedBiblionumber] (single result), returns an empty page with totalCount = 1 and does not request it.
     */
    suspend fun searchByAuthor(authorityId: String, offset: Int, excludedBiblionumber: String): SearchPageDto

    /** Throws IOException (network) or SourceException (HTTP not 2xx, any 3xx included, unexpected HTML). */
    suspend fun getBookDetail(biblionumber: String): BookDetailDto
}
