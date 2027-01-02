package com.javiervav.librarycatalog.data.datasource.remote

import com.javiervav.librarycatalog.data.di.AppInfo
import com.javiervav.librarycatalog.data.di.DataModule
import com.javiervav.librarycatalog.data.fixture
import com.javiervav.librarycatalog.data.model.genreName
import com.javiervav.librarycatalog.data.network.LanguageInterceptor
import com.javiervav.librarycatalog.domain.model.BookOrderModel
import com.javiervav.librarycatalog.domain.model.ComicOriginModel
import com.javiervav.librarycatalog.domain.model.ComicThemeModel
import com.javiervav.librarycatalog.domain.model.YearRangeModel
import java.io.IOException
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.jsoup.Jsoup

/**
 * Simulated responses only: a canned application interceptor sits after the real
 * [LanguageInterceptor], so the requests it records are the ones that would go on the wire.
 */
class OpacCatalogRemoteDataSourceTest {

    private class Canned(val code: Int, val location: String? = null, val body: String = "") {
        fun response(request: Request): Response = Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("canned")
            .apply { if (location != null) header("Location", location) }
            .body(body.toResponseBody("text/html".toMediaType()))
            .build()
    }

    private class Harness(private val responses: List<Canned>) {
        val requests = mutableListOf<Request>()
        private val terminal = Interceptor { chain ->
            requests += chain.request()
            responses[requests.size - 1].response(chain.request())
        }
        val client: OkHttpClient = OkHttpClient.Builder()
            .followRedirects(false)
            .addInterceptor(LanguageInterceptor)
            .addInterceptor(terminal)
            .build()
        val source = OpacCatalogRemoteDataSource(client, Dispatchers.Unconfined)
    }

    private val detailPage get() = fixture("detail-1803751.html")

    private val clock = Clock.fixed(Instant.parse("2027-01-01T12:00:00Z"), ZoneOffset.UTC)

    @Test
    fun `searchUrl sends an empty idx for keyword search`() {
        val url = searchUrl("frank miller", 0)

        assertEquals(listOf(""), url.queryParameterValues("idx"))
        assertTrue(url.encodedQuery.orEmpty().split("&").contains("idx="))
        assertEquals("frank miller", url.queryParameter("q"))
        assertEquals("branch:BC", url.queryParameter("branch_group_limit"))
        assertEquals("0", url.queryParameter("offset"))
    }

    @Test
    fun `search request after the language interceptor keeps empty idx and adds language`() = runTest {
        val harness = Harness(listOf(Canned(200, body = fixture("search-keyword-frank-miller.html"))))

        harness.source.search("frank miller", 0)

        val url = harness.requests.single().url
        assertEquals(listOf(""), url.queryParameterValues("idx"))
        assertTrue(url.encodedQuery.orEmpty().split("&").contains("idx="))
        assertEquals("es-ES", url.queryParameter("language"))
        assertNull(url.queryParameter("sort_by"))
    }

    @Test
    fun `the app client does not follow redirects`() {
        assertFalse(DataModule.provideOkHttpClient(AppInfo("1.0", "16")).followRedirects)
    }

    @Test
    fun `2xx search page is parsed as before`() = runTest {
        val harness = Harness(listOf(Canned(200, body = fixture("search-quijote.html"))))

        val page = harness.source.search("quijote", 0)

        assertTrue(page.results.isNotEmpty())
        assertEquals(1, harness.requests.size)
    }

    @Test
    fun `redirect to opac-detail requests the detail with language and gives a one-element page`() = runTest {
        val harness = Harness(
            listOf(
                Canned(302, location = "/cgi-bin/koha/opac-detail.pl?biblionumber=999"),
                Canned(200, body = detailPage),
            ),
        )

        val page = harness.source.search("quijote", 20)

        assertEquals(2, harness.requests.size)
        val detailRequest = harness.requests[1].url
        assertEquals("/cgi-bin/koha/opac-detail.pl", detailRequest.encodedPath)
        assertEquals("999", detailRequest.queryParameter("biblionumber"))
        assertEquals("es-ES", detailRequest.queryParameter("language"))
        assertEquals(false, page.hasNextPage)
        assertEquals(1, page.totalCount)
        val result = page.results.single()
        assertEquals("999", result.biblionumber)
        assertEquals("Quijote / Salman Rushdie ; traducción del inglés por Javier Calvo", result.title)
        assertEquals(", 2020", result.rawDate)
    }

    @Test
    fun `absolute Location to opac-detail is accepted`() = runTest {
        val harness = Harness(
            listOf(
                Canned(301, location = "https://catalogo-rbgalicia.xunta.gal/cgi-bin/koha/opac-detail.pl?biblionumber=5"),
                Canned(200, body = detailPage),
            ),
        )

        assertEquals("5", harness.source.search("q", 0).results.single().biblionumber)
    }

    @Test
    fun `redirect to another path is a SourceException`() = runTest {
        val harness = Harness(listOf(Canned(302, location = "/cgi-bin/koha/errors/404.pl")))

        assertFailsWith<SourceException> { harness.source.search("q", 0) }
        assertEquals(1, harness.requests.size)
    }

    @Test
    fun `redirect without Location is a SourceException`() = runTest {
        assertFailsWith<SourceException> { Harness(listOf(Canned(302))).source.search("q", 0) }
    }

    @Test
    fun `redirect to opac-detail without biblionumber is a SourceException`() = runTest {
        for (location in listOf(
            "/cgi-bin/koha/opac-detail.pl",
            "/cgi-bin/koha/opac-detail.pl?biblionumber=",
        )) {
            assertFailsWith<SourceException> {
                Harness(listOf(Canned(302, location = location))).source.search("q", 0)
            }
        }
    }

    @Test
    fun `non 2xx search is a SourceException`() = runTest {
        assertFailsWith<SourceException> { Harness(listOf(Canned(403))).source.search("q", 0) }
    }

    @Test
    fun `failure of the detail request propagates`() = runTest {
        val location = "/cgi-bin/koha/opac-detail.pl?biblionumber=9"
        assertFailsWith<SourceException> {
            Harness(listOf(Canned(302, location = location), Canned(500))).source.search("q", 0)
        }
        assertFailsWith<SourceException> {
            Harness(listOf(Canned(302, location = location), Canned(302, location = "/cgi-bin/koha/errors/404.pl")))
                .source.search("q", 0)
        }
        assertFailsWith<SourceException> {
            Harness(listOf(Canned(302, location = location), Canned(200, body = "<html></html>")))
                .source.search("q", 0)
        }
    }

    @Test
    fun `getBookDetail requests opac-detail with language and parses the page`() = runTest {
        val harness = Harness(listOf(Canned(200, body = detailPage)))

        val detail = harness.source.getBookDetail("1803751")

        val url = harness.requests.single().url
        assertEquals("/cgi-bin/koha/opac-detail.pl", url.encodedPath)
        assertEquals("1803751", url.queryParameter("biblionumber"))
        assertEquals("es-ES", url.queryParameter("language"))
        assertEquals("1803751", detail.biblionumber)
        assertTrue(detail.items.isNotEmpty())
    }

    @Test
    fun `detailUrl asks only for the copies of the target library`() {
        assertEquals(
            "$OPAC_BASE_URL/cgi-bin/koha/opac-detail.pl" +
                "?biblionumber=2118251&viewallitems=1&homebranch=BC",
            detailUrl("2118251").toString(),
        )
    }

    @Test
    fun `getBookDetail sends one request with the library filter and the language`() = runTest {
        val harness = Harness(listOf(Canned(200, body = fixture("detail-2118251-bc.html"))))

        harness.source.getBookDetail("2118251")

        assertEquals(
            "biblionumber=2118251&viewallitems=1&homebranch=BC&language=es-ES",
            harness.requests.single().url.encodedQuery,
        )
    }

    @Test
    fun `single search result requests the filtered detail although Location has no filter`() = runTest {
        val harness = Harness(
            listOf(
                Canned(302, location = "/cgi-bin/koha/opac-detail.pl?biblionumber=2118251"),
                Canned(200, body = fixture("detail-2118251-bc.html")),
            ),
        )

        val page = harness.source.search("el abismo del olvido", 0)

        assertEquals(2, harness.requests.size)
        assertEquals(
            "biblionumber=2118251&viewallitems=1&homebranch=BC&language=es-ES",
            harness.requests[1].url.encodedQuery,
        )
        assertTrue(page.results.single().availableAtTargetLibrary)
    }

    @Test
    fun `getBookDetail without copies at the target library does not request more pages`() = runTest {
        val harness = Harness(
            listOf(Canned(200, body = fixture("detail-2118251-other-libraries.html"))),
        )

        val detail = harness.source.getBookDetail("2118251")

        assertEquals(1, harness.requests.size)
        assertEquals(25, detail.items.size)
    }

    @Test
    fun `getBookDetail treats any other 3xx or non 2xx as SourceException`() = runTest {
        for (canned in listOf(
            Canned(302, location = "/cgi-bin/koha/opac-blocked.pl"),
            Canned(302, location = "/cgi-bin/koha/opac-detail.pl?biblionumber=1"),
            Canned(302),
            Canned(404),
        )) {
            assertFailsWith<SourceException> { Harness(listOf(canned)).source.getBookDetail("1") }
        }
    }

    @Test
    fun `getBookDetail redirect to errors 404 with absolute Location is NotFoundException`() = runTest {
        val location = "https://catalogo-rbgalicia.xunta.gal/cgi-bin/koha/errors/404.pl"
        assertFailsWith<NotFoundException> {
            Harness(listOf(Canned(302, location = location))).source.getBookDetail("1")
        }
    }

    @Test
    fun `getBookDetail redirect to errors 404 with relative Location is NotFoundException`() = runTest {
        for (location in listOf("/cgi-bin/koha/errors/404.pl", "errors/404.pl", "/cgi-bin/koha/errors/404.pl?x=1")) {
            assertFailsWith<NotFoundException> {
                Harness(listOf(Canned(301, location = location))).source.getBookDetail("1")
            }
        }
    }

    @Test
    fun `search with a single result whose detail redirects to errors 404 is a SourceException`() = runTest {
        val harness = Harness(
            listOf(
                Canned(302, location = "/cgi-bin/koha/opac-detail.pl?biblionumber=9"),
                Canned(302, location = "/cgi-bin/koha/errors/404.pl"),
            ),
        )

        assertFailsWith<SourceException> { harness.source.search("q", 0) }
        assertEquals(2, harness.requests.size)
    }

    @Test
    fun `search requests send no sort_by`() {
        assertNull(searchUrl("frank miller", 0).queryParameter("sort_by"))
    }

    @Test
    fun `toSortBy maps both orders`() {
        assertEquals("pubdate_dsc", BookOrderModel.NEWEST_FIRST.toSortBy())
        assertEquals("pubdate_asc", BookOrderModel.OLDEST_FIRST.toSortBy())
    }

    @Test
    fun `searchByAuthor requests the authority number with the library limit`() = runTest {
        val harness = Harness(listOf(Canned(200, body = fixture("obras-an-109788.html"))))

        val page = harness.source.searchByAuthor("109788", "pubdate_dsc", 20)

        val url = harness.requests.single().url
        assertEquals("/cgi-bin/koha/opac-search.pl", url.encodedPath)
        assertEquals("an:109788", url.queryParameter("q"))
        assertEquals(listOf(""), url.queryParameterValues("idx"))
        assertEquals("branch:BC", url.queryParameter("branch_group_limit"))
        assertEquals("20", url.queryParameter("offset"))
        assertEquals(listOf("pubdate_dsc"), url.queryParameterValues("sort_by"))
        assertEquals("es-ES", url.queryParameter("language"))
        assertEquals(13, page.results.size)
    }

    @Test
    fun `searchByAuthor redirected to a single book requests its detail`() = runTest {
        val harness = Harness(
            listOf(
                Canned(302, location = "/cgi-bin/koha/opac-detail.pl?biblionumber=9"),
                Canned(200, body = detailPage),
            ),
        )

        val page = harness.source.searchByAuthor("109788", "pubdate_asc", 0)

        assertEquals(2, harness.requests.size)
        assertEquals("pubdate_asc", harness.requests.first().url.queryParameter("sort_by"))
        assertNull(harness.requests.last().url.queryParameter("sort_by"))
        assertEquals("9", page.results.single().biblionumber)
        assertEquals(1, page.totalCount)
    }

    @Test
    fun `searchByAuthor failures are SourceException`() = runTest {
        for (canned in listOf(Canned(500), Canned(302, location = "/cgi-bin/koha/errors/404.pl"))) {
            val harness = Harness(listOf(canned))

            assertFailsWith<SourceException> {
                harness.source.searchByAuthor("109788", "pubdate_dsc", 0)
            }
            assertEquals(1, harness.requests.size)
        }
    }

    /** Text and link of every value of the saved "Xénero" filter of the web. */
    private val genreFacet: Map<String, String> by lazy {
        Jsoup.parse(fixture("genre-facet.html"))
            .select("li#index-term-genre_id span.facet-label > a")
            .associate { it.text() to it.attr("href") }
    }

    @Test
    fun `every theme has its own genre name, which is a comic one`() {
        val names = ComicThemeModel.entries.map { it.genreName() }

        assertEquals(14, names.size)
        assertEquals(names.size, names.toSet().size)
        assertTrue(names.all { it.startsWith("Cómic ") })
    }

    @Test
    fun `every genre name is in the saved filter of the web, linked with the same encoding`() {
        for (theme in ComicThemeModel.entries) {
            val name = theme.genreName()
            val link = assertNotNull(genreFacet[name], "$name is not in the filter")
            val twiceEncoded = encodeGenre(name).replace("%", "%25")

            assertTrue(link.contains("limit=index-term-genre.raw:$twiceEncoded&"), "$name: $link")
        }
    }

    @Test
    fun `encodeGenre uses ISO-8859-1 and writes spaces as percent 20`() {
        assertEquals("C%F3mic%20de%20terror", encodeGenre("Cómic de terror"))
        assertEquals("C%F3mic%20de%20superh%E9roes", encodeGenre("Cómic de superhéroes"))
        assertTrue(ComicThemeModel.entries.none { "+" in encodeGenre(it.genreName()) })
    }

    @Test
    fun `toSortBy maps the order by popularity`() {
        assertEquals("popularity_dsc", BookOrderModel.MOST_POPULAR.toSortBy())
    }

    private fun request(
        genres: List<String> = listOf("Cómic histórico"),
        audiences: List<Char> = emptyList(),
        years: IntRange? = null,
        sortBy: String = "popularity_dsc",
        offset: Int = 0,
        excludesComicRoom: Boolean = false,
        loanableBooksOnly: Boolean = false,
    ) = ThemeSearchRequest(
        genres,
        audiences,
        years,
        sortBy,
        offset,
        excludesComicRoom,
        loanableBooksOnly,
    )

    /** Raw query of a theme search, with what the language interceptor adds. */
    private suspend fun rawQuery(request: ThemeSearchRequest): String? {
        val harness = Harness(listOf(Canned(200, body = fixture("search-quijote.html"))))
        harness.source.searchByTheme(request)
        return harness.requests.single().url.encodedQuery
    }

    private val themeStart = "idx=&q=*&limit=branch%3ABC" +
        "&limit=index-term-genre.raw%3AC%25F3mic%2520hist%25F3rico"

    private fun themeEnd(offset: Int = 0) = "&sort_by=popularity_dsc&offset=$offset&language=es-ES"

    private val themeStartWithoutComicRoom = "idx=kw&q=*" +
        "&op=not&idx=callnum&q=CE" +
        "&op=not&idx=callnum&q=CA" +
        "&op=not&idx=callnum&q=CM" +
        "&op=not&idx=callnum&q=CU" +
        "&limit=branch%3ABC&limit=index-term-genre.raw%3AC%25F3mic%2520hist%25F3rico"

    @Test
    fun `searchByTheme leaving out the comics room sends a not term per code, in order`() = runTest {
        val query = rawQuery(request(audiences = listOf('b', 'c'), excludesComicRoom = true))

        assertEquals(
            themeStartWithoutComicRoom + "&limit=mc-ta.raw%3Ab&limit=mc-ta.raw%3Ac" + themeEnd(),
            query,
        )
    }

    @Test
    fun `searchByTheme leaves out the comics room with origin, years and offset`() = runTest {
        val query = rawQuery(
            request(
                genres = listOf("Cómic histórico", "Cómic europeo"),
                audiences = listOf('b', 'c'),
                years = 2022..2027,
                offset = 20,
                excludesComicRoom = true,
            ),
        )

        assertEquals(
            themeStartWithoutComicRoom +
                "&limit=index-term-genre.raw%3AC%25F3mic%2520europeo" +
                "&limit=mc-ta.raw%3Ab&limit=mc-ta.raw%3Ac" +
                "&limit-yr=2022-2027" +
                themeEnd(20),
            query,
        )
    }

    @Test
    fun `searchByTheme of loanable books sends the item and record types before the ages`() =
        runTest {
            val query = rawQuery(
                request(
                    genres = listOf("Fantasía"),
                    audiences = listOf('a', 'b', 'c'),
                    years = 2022..2027,
                    offset = 20,
                    excludesComicRoom = true,
                    loanableBooksOnly = true,
                ),
            )

            assertEquals(
                "idx=kw&q=*" +
                    "&op=not&idx=callnum&q=CE&op=not&idx=callnum&q=CA" +
                    "&op=not&idx=callnum&q=CM&op=not&idx=callnum&q=CU" +
                    "&limit=branch%3ABC&limit=index-term-genre.raw%3AFantas%25EDa" +
                    "&limit=itype.raw%3ALP&limit=rtype%3Aa" +
                    "&limit=mc-ta.raw%3Aa&limit=mc-ta.raw%3Ab&limit=mc-ta.raw%3Ac" +
                    "&limit-yr=2022-2027" +
                    themeEnd(20),
                query,
            )
        }

    @Test
    fun `searchByTheme of loanable books redirected to a single book requests its detail`() =
        runTest {
            val harness = Harness(
                listOf(
                    Canned(302, location = "/cgi-bin/koha/opac-detail.pl?biblionumber=9"),
                    Canned(200, body = detailPage),
                ),
            )

            val page = harness.source.searchByTheme(
                request(
                    genres = listOf("Miedo"),
                    audiences = listOf('a'),
                    excludesComicRoom = true,
                    loanableBooksOnly = true,
                ),
            )

            assertEquals(2, harness.requests.size)
            assertNull(harness.requests.last().url.queryParameter("limit"))
            assertNull(harness.requests.last().url.queryParameter("op"))
            assertEquals("9", page.results.single().biblionumber)
            assertEquals(false, page.hasNextPage)
            assertEquals(1, page.totalCount)
        }

    @Test
    fun `searchByTheme without filters sends the raw url tried on the web`() = runTest {
        val harness = Harness(listOf(Canned(200, body = fixture("search-quijote.html"))))

        harness.source.searchByTheme(request(genres = listOf("Cómic de terror"), offset = 20))

        val url = harness.requests.single().url
        assertEquals("/cgi-bin/koha/opac-search.pl", url.encodedPath)
        assertEquals(
            "idx=&q=*&limit=branch%3ABC&limit=index-term-genre.raw%3AC%25F3mic%2520de%2520terror" +
                "&sort_by=popularity_dsc&offset=20&language=es-ES",
            url.encodedQuery,
        )
        assertEquals("*", url.queryParameter("q"))
        assertEquals(
            listOf("branch:BC", "index-term-genre.raw:C%F3mic%20de%20terror"),
            url.queryParameterValues("limit"),
        )
        assertNull(url.queryParameter("branch_group_limit"))
        assertNull(url.queryParameter("limit-yr"))
    }

    @Test
    fun `searchByTheme sends a second genre encoded twice`() = runTest {
        val query = rawQuery(request(genres = listOf("Cómic histórico", "Cómic europeo")))

        assertEquals(
            themeStart + "&limit=index-term-genre.raw%3AC%25F3mic%2520europeo" + themeEnd(),
            query,
        )
    }

    @Test
    fun `searchByTheme sends a single audience as a ta limit`() = runTest {
        val query = rawQuery(request(audiences = listOf('d')))

        assertEquals(themeStart + "&limit=ta.raw%3Ad" + themeEnd(), query)
    }

    @Test
    fun `searchByTheme sends several audiences as mc-ta limits, one per value`() = runTest {
        val query = rawQuery(request(audiences = listOf('e', 'a')))

        assertEquals(themeStart + "&limit=mc-ta.raw%3Ae&limit=mc-ta.raw%3Aa" + themeEnd(), query)
    }

    @Test
    fun `searchByTheme sends the years with both ends`() = runTest {
        assertEquals(
            themeStart + "&limit-yr=2022-2027" + themeEnd(),
            rawQuery(request(years = 2022..2027)),
        )
        assertEquals(
            themeStart + "&limit-yr=2019-2019" + themeEnd(),
            rawQuery(request(years = 2019..2019)),
        )
    }

    @Test
    fun `searchByTheme sends every filter together, also on later pages`() = runTest {
        for (offset in listOf(0, 20)) {
            val query = rawQuery(
                request(
                    genres = listOf("Cómic histórico", "Cómic europeo"),
                    audiences = listOf('b', 'c'),
                    years = 2022..2027,
                    offset = offset,
                ),
            )

            assertEquals(
                themeStart +
                    "&limit=index-term-genre.raw%3AC%25F3mic%2520europeo" +
                    "&limit=mc-ta.raw%3Ab&limit=mc-ta.raw%3Ac" +
                    "&limit-yr=2022-2027" +
                    themeEnd(offset),
                query,
                "offset $offset",
            )
        }
    }

    @Test
    fun `searchByTheme redirected to a single book requests its detail`() = runTest {
        val harness = Harness(
            listOf(
                Canned(302, location = "/cgi-bin/koha/opac-detail.pl?biblionumber=9"),
                Canned(200, body = detailPage),
            ),
        )

        val page = harness.source.searchByTheme(
            request(genres = listOf("Cómic erótico"), audiences = listOf('d'), years = 2000..2020),
        )

        assertEquals(2, harness.requests.size)
        assertNull(harness.requests.last().url.queryParameter("sort_by"))
        assertNull(harness.requests.last().url.queryParameter("limit"))
        assertNull(harness.requests.last().url.queryParameter("limit-yr"))
        assertEquals("9", page.results.single().biblionumber)
        assertEquals(false, page.hasNextPage)
        assertEquals(1, page.totalCount)
    }

    @Test
    fun `searchByTheme failures are SourceException`() = runTest {
        for (canned in listOf(Canned(500), Canned(302, location = "/cgi-bin/koha/errors/404.pl"))) {
            val harness = Harness(listOf(canned))

            assertFailsWith<SourceException> {
                harness.source.searchByTheme(request(genres = listOf("Cómic manga")))
            }
            assertEquals(1, harness.requests.size)
        }
    }

    @Test
    fun `toClosedRange keeps both ends`() {
        assertEquals(2015..2020, YearRangeModel(from = 2015, to = 2020).toClosedRange(clock))
        assertEquals(2019..2019, YearRangeModel(from = 2019, to = 2019).toClosedRange(clock))
    }

    @Test
    fun `toClosedRange completes a missing end with 1900 or the current year`() {
        assertEquals(2015..2027, YearRangeModel(from = 2015, to = null).toClosedRange(clock))
        assertEquals(1900..2010, YearRangeModel(from = null, to = 2010).toClosedRange(clock))
    }

    @Test
    fun `every origin genre is in the saved filter of the web`() {
        for (origin in ComicOriginModel.entries) {
            val name = origin.genreName()
            val link = assertNotNull(genreFacet[name], "$name is not in the filter")
            val twiceEncoded = encodeGenre(name).replace("%", "%25")

            assertTrue(link.contains("limit=index-term-genre.raw:$twiceEncoded&"), "$name: $link")
        }
    }

    @Test
    fun `getBookDetail propagates IOException`() = runTest {
        val failing = OkHttpClient.Builder()
            .addInterceptor(Interceptor { throw IOException("offline") })
            .build()

        assertFailsWith<IOException> {
            OpacCatalogRemoteDataSource(failing, Dispatchers.Unconfined).getBookDetail("1")
        }
    }
}
