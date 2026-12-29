package com.javiervav.librarycatalog.data.datasource.remote

import com.javiervav.librarycatalog.data.di.DefaultDispatcher
import com.javiervav.librarycatalog.data.model.ComicNewsPageDto
import com.javiervav.librarycatalog.data.network.await
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request

private const val SHELVES_PATH = "cgi-bin/koha/opac-shelves.pl"

/**
 * Koha OPAC implementation, limited to the list [COMIC_NEWS_SHELF_NUMBER] of `opac-shelves.pl`
 * (ADR-060). Each call is one request with the single OPAC client. Anything but 2xx, redirects
 * included, is a [SourceException]. The `Content-Type` is not checked: the server announces the
 * RSS as `text/html`, so only the structure of the body tells whether it is valid.
 */
internal class OpacComicNewsRemoteDataSource @Inject constructor(
    private val client: OkHttpClient,
    @DefaultDispatcher private val dispatcher: CoroutineDispatcher,
) : ComicNewsRemoteDataSource {

    override suspend fun getPage(page: Int): ComicNewsPageDto =
        fetch(comicNewsPageUrl(page), ::parseComicNewsPage)

    override suspend fun getAllIds(): List<String> =
        fetch(comicNewsRssUrl(), ::parseComicNewsRss)

    private suspend fun <T> fetch(url: HttpUrl, parse: (String) -> T): T {
        val request = Request.Builder().url(url).get().build()
        client.newCall(request).await().use { response ->
            if (!response.isSuccessful) {
                throw SourceException("List request failed with HTTP ${response.code}")
            }
            val body = response.body
            return withContext(dispatcher) { parse(body.string()) }
        }
    }
}

/** Newest first. [page] is 1-based. */
internal fun comicNewsPageUrl(page: Int): HttpUrl =
    shelvesUrlBuilder()
        .addQueryParameter("sortfield", "dateadded")
        .addQueryParameter("direction", "desc")
        .addQueryParameter("page", page.toString())
        .build()

/** The whole list in one response, without paging. */
internal fun comicNewsRssUrl(): HttpUrl =
    shelvesUrlBuilder()
        .addQueryParameter("rss", "1")
        .build()

private fun shelvesUrlBuilder(): HttpUrl.Builder =
    OPAC_BASE_URL.toHttpUrl().newBuilder()
        .addPathSegments(SHELVES_PATH)
        .addQueryParameter("op", "view")
        .addQueryParameter("shelfnumber", COMIC_NEWS_SHELF_NUMBER)
