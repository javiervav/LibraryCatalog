package com.javiervav.librarycatalog.data.datasource.remote

import com.javiervav.librarycatalog.data.di.DefaultDispatcher
import com.javiervav.librarycatalog.data.model.BookDetailDto
import com.javiervav.librarycatalog.data.model.SearchPageDto
import com.javiervav.librarycatalog.data.model.toSearchResultDto
import com.javiervav.librarycatalog.data.network.await
import com.javiervav.librarycatalog.domain.model.BookOrderModel
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response

internal const val OPAC_BASE_URL = "https://catalogo-rbgalicia.xunta.gal"
private const val SEARCH_PATH = "cgi-bin/koha/opac-search.pl"
private const val DETAIL_PATH = "cgi-bin/koha/opac-detail.pl"
private const val NOT_FOUND_PATH = "/cgi-bin/koha/errors/404.pl"

/** Code of González Garcés in the OPAC. */
private const val LIBRARY_CODE = "BC"

/** Search limit that keeps only the books of González Garcés. */
private const val LIBRARY_LIMIT = "branch:$LIBRARY_CODE"

/**
 * Koha OPAC implementation. It only requests `opac-search.pl` or `opac-detail.pl` when called, and the caller does
 * so on an explicit user action (ADR-001). The `language` parameter is added by the
 * interceptor (ADR-007).
 */
internal class OpacCatalogRemoteDataSource @Inject constructor(
    private val client: OkHttpClient,
    @DefaultDispatcher private val dispatcher: CoroutineDispatcher,
) : CatalogRemoteDataSource {

    override suspend fun searchByAuthor(authorityId: String, sortBy: String, offset: Int): SearchPageDto =
        requestSearch(searchUrl("an:$authorityId", offset, sortBy))

    override suspend fun search(query: String, offset: Int): SearchPageDto = requestSearch(searchUrl(query, offset))

    override suspend fun searchByTheme(request: ThemeSearchRequest): SearchPageDto =
        requestSearch(themeSearchUrl(request))

    private suspend fun requestSearch(url: HttpUrl): SearchPageDto {
        val request = Request.Builder().url(url).get().build()
        val singleResult = client.newCall(request).await().use { response ->
            if (response.code in 300..399) {
                return@use singleResultBiblionumber(response)
                    ?: throw SourceException("Search request redirected unexpectedly (HTTP ${response.code})")
            }
            if (!response.isSuccessful) {
                throw SourceException("Search request failed with HTTP ${response.code}")
            }
            val body = response.body
            return withContext(dispatcher) { parseSearchResults(body.string()) }
        }
        // The biblionumber of the result is the one from Location, not the one read from the HTML.
        // The list operations of the repository never return NotFound (ADR-033): a missing
        // record here is an unexpected response.
        val detail = try {
            getBookDetail(singleResult)
        } catch (_: NotFoundException) {
            throw SourceException("Single search result redirected to the not-found page")
        }.copy(biblionumber = singleResult)
        return SearchPageDto(
            results = listOf(detail.toSearchResultDto()),
            hasNextPage = false,
            totalCount = 1,
        )
    }

    override suspend fun getBookDetail(biblionumber: String): BookDetailDto {
        val request = Request.Builder().url(detailUrl(biblionumber)).get().build()
        client.newCall(request).await().use { response ->
            if (response.code in 300..399 && redirectsToNotFound(response)) {
                throw NotFoundException("Detail request redirected to the not-found page")
            }
            if (!response.isSuccessful) {
                throw SourceException("Detail request failed with HTTP ${response.code}")
            }
            val body = response.body
            return withContext(dispatcher) { parseBookDetail(body.string()) }
        }
    }

    /** True if `Location`, resolved against the requested URL, has the path of `errors/404.pl` (ADR-033). */
    private fun redirectsToNotFound(response: Response): Boolean {
        val location = response.header("Location") ?: return false
        val target = response.request.url.resolve(location) ?: return false
        return target.encodedPath == NOT_FOUND_PATH
    }

    /** Biblionumber of a redirect to `opac-detail.pl`, or null for any other redirect. */
    private fun singleResultBiblionumber(response: Response): String? {
        val location = response.header("Location") ?: return null
        val target = response.request.url.resolve(location) ?: return null
        if (target.encodedPath != "/$DETAIL_PATH") return null
        return target.queryParameter("biblionumber")?.takeIf { it.isNotEmpty() }
    }
}

/**
 * NEWEST_FIRST -> "pubdate_dsc", OLDEST_FIRST -> "pubdate_asc",
 * MOST_POPULAR -> "popularity_dsc".
 */
internal fun BookOrderModel.toSortBy(): String = when (this) {
    BookOrderModel.NEWEST_FIRST -> "pubdate_dsc"
    BookOrderModel.OLDEST_FIRST -> "pubdate_asc"
    BookOrderModel.MOST_POPULAR -> "popularity_dsc"
}

/** [sortBy] null: the parameter is not sent. */
internal fun searchUrl(query: String, offset: Int, sortBy: String? = null): HttpUrl =
    OPAC_BASE_URL.toHttpUrl().newBuilder()
        .addPathSegments(SEARCH_PATH)
        .addQueryParameter("idx", "")
        .addQueryParameter("q", query)
        .addQueryParameter("branch_group_limit", LIBRARY_LIMIT)
        .addQueryParameter("offset", offset.toString())
        .apply { if (sortBy != null) addQueryParameter("sort_by", sortBy) }
        .build()

/**
 * The books of a theme at González Garcés, of comics or for children, in the form tried on the web
 * (ADR-071, ADR-076, ADR-078): the library goes in a `limit`, not in `branch_group_limit`, and
 * each genre name is encoded twice.
 * Leaving out the comics room takes the form of the advanced search, with one "not" term per call
 * number code (ADR-081): a NOT inside `q` does not exclude anything.
 */
internal fun themeSearchUrl(request: ThemeSearchRequest): HttpUrl {
    val builder = OPAC_BASE_URL.toHttpUrl().newBuilder()
        .addPathSegments(SEARCH_PATH)
        .addQueryParameter("idx", if (request.excludesComicRoom) "kw" else "")
        .addQueryParameter("q", "*")
    if (request.excludesComicRoom) {
        // The OPAC matches by position: each "op" joins the term that follows it, and the first
        // term (the "idx" and "q" above) carries none.
        for (code in COMIC_ROOM_CODES) {
            builder.addQueryParameter("op", "not")
                .addQueryParameter("idx", "callnum")
                .addQueryParameter("q", code)
        }
    }
    builder.addQueryParameter("limit", LIBRARY_LIMIT)
    for (genre in request.genres) {
        // Not addEncodedQueryParameter: each "%" of encodeGenre has to become "%25".
        builder.addQueryParameter("limit", "index-term-genre.raw:${encodeGenre(genre)}")
    }
    if (request.loanableBooksOnly) {
        // Loanable item type and language material as record type, which leaves out the videos.
        builder.addQueryParameter("limit", "itype.raw:LP")
            .addQueryParameter("limit", "rtype:a")
    }
    // A single audience goes as it is; several need the "mc-" form to add up. No other "mc-" limit
    // can go with them: the OPAC joins all of them with "or", even across fields.
    val audienceIndex = if (request.audiences.size > 1) "mc-ta.raw" else "ta.raw"
    for (audience in request.audiences) {
        builder.addQueryParameter("limit", "$audienceIndex:$audience")
    }
    request.years?.let { builder.addQueryParameter("limit-yr", "${it.first}-${it.last}") }
    return builder
        .addQueryParameter("sort_by", request.sortBy)
        .addQueryParameter("offset", request.offset.toString())
        .build()
}

/**
 * Detail page with only the copies of González Garcés. Without the filter the OPAC lists the
 * copies of every library in pages of 25, and only the first page is read (ADR-074).
 */
internal fun detailUrl(biblionumber: String): HttpUrl =
    OPAC_BASE_URL.toHttpUrl().newBuilder()
        .addPathSegments(DETAIL_PATH)
        .addQueryParameter("biblionumber", biblionumber)
        .addQueryParameter("viewallitems", "1")
        .addQueryParameter("homebranch", LIBRARY_CODE)
        .build()
