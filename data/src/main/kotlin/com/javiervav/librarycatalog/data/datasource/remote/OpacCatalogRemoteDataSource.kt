package com.javiervav.librarycatalog.data.datasource.remote

import com.javiervav.librarycatalog.data.di.DefaultDispatcher
import com.javiervav.librarycatalog.data.model.SearchPageDto
import com.javiervav.librarycatalog.data.network.await
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request

private const val OPAC_BASE_URL = "https://catalogo-rbgalicia.xunta.gal"
private const val SEARCH_PATH = "cgi-bin/koha/opac-search.pl"

/**
 * Koha OPAC implementation. It only requests `opac-search.pl` when called, and the caller does
 * so on an explicit user action (ADR-001). The `language` parameter is added by the
 * interceptor (ADR-007).
 */
internal class OpacCatalogRemoteDataSource @Inject constructor(
    private val client: OkHttpClient,
    @DefaultDispatcher private val dispatcher: CoroutineDispatcher,
) : CatalogRemoteDataSource {

    override suspend fun search(query: String, offset: Int): SearchPageDto {
        val request = Request.Builder().url(searchUrl(query, offset)).get().build()
        client.newCall(request).await().use { response ->
            if (!response.isSuccessful) {
                throw SourceException("Search request failed with HTTP ${response.code}")
            }
            val body = response.body
            return withContext(dispatcher) { parseSearchResults(body.string()) }
        }
    }
}

internal fun searchUrl(query: String, offset: Int): HttpUrl =
    OPAC_BASE_URL.toHttpUrl().newBuilder()
        .addPathSegments(SEARCH_PATH)
        .addQueryParameter("idx", "ti")
        .addQueryParameter("q", query)
        .addQueryParameter("branch_group_limit", "branch:BC")
        .addQueryParameter("offset", offset.toString())
        .build()
