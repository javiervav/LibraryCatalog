package com.javiervav.librarycatalog.data.datasource.remote

import com.javiervav.librarycatalog.data.model.SearchPageDto

internal interface CatalogRemoteDataSource {
    /** Throws IOException (network) or SourceException (HTTP not 2xx, unexpected HTML). */
    suspend fun search(query: String, offset: Int): SearchPageDto
}
