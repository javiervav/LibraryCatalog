package com.javiervav.librarycatalog.data.datasource.remote

import com.javiervav.librarycatalog.data.model.ComicNewsPageDto

/** The public list of the library with the new adult comics (ADR-060). */
internal const val COMIC_NEWS_SHELF_NUMBER = "681"

internal interface ComicNewsRemoteDataSource {
    /** page is 1-based (OPAC). Throws IOException, SourceException or ListUnavailableException. */
    suspend fun getPage(page: Int): ComicNewsPageDto

    /** Biblionumbers of the RSS, in feed order. Throws IOException or SourceException. */
    suspend fun getAllIds(): List<String>
}
