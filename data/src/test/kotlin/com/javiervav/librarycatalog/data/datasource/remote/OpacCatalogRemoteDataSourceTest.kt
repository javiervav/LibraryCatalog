package com.javiervav.librarycatalog.data.datasource.remote

import com.javiervav.librarycatalog.data.di.AppInfo
import com.javiervav.librarycatalog.data.di.DataModule
import com.javiervav.librarycatalog.data.network.LanguageInterceptor
import com.javiervav.librarycatalog.domain.model.BookOrderModel
import com.javiervav.librarycatalog.domain.model.ComicThemeModel
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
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

    private fun fixture(name: String): String =
        checkNotNull(javaClass.classLoader?.getResourceAsStream(name)) { "Missing $name" }
            .use { it.readBytes().toString(Charsets.UTF_8) }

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

    @Test
    fun `searchUrl sends an empty idx for keyword search`() {
        val url = searchUrl("frank miller", 0)

        assertEquals(listOf(""), url.queryParameterValues("idx"))
        assertTrue(url.encodedQuery.orEmpty().split("&").contains("idx="))
        assertEquals("frank miller", url.queryParameter("q"))
        assertEquals("branch:BC", url.queryParameter("branch_group_limit"))
        assertEquals("0", url.queryParameter("offset"))
        assertFalse(url.queryParameterValues("idx").contains("ti"))
    }

    @Test
    fun `search request after the language interceptor keeps empty idx and adds language`() = runTest {
        val harness = Harness(listOf(Canned(200, body = fixture("search-keyword-frank-miller.html"))))

        harness.source.search("frank miller", 0)

        val url = harness.requests.single().url
        assertEquals(listOf(""), url.queryParameterValues("idx"))
        assertTrue(url.encodedQuery.orEmpty().split("&").contains("idx="))
        assertEquals("es-ES", url.queryParameter("language"))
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

            assertFailsWith<SourceException> { harness.source.searchByAuthor("109788", "pubdate_dsc", 0) }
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

    @Test
    fun `searchByGenre sends the raw url tried on the web`() = runTest {
        val harness = Harness(listOf(Canned(200, body = fixture("search-quijote.html"))))

        harness.source.searchByGenre("Cómic de terror", "popularity_dsc", 20)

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
    }

    @Test
    fun `searchByGenre redirected to a single book requests its detail`() = runTest {
        val harness = Harness(
            listOf(
                Canned(302, location = "/cgi-bin/koha/opac-detail.pl?biblionumber=9"),
                Canned(200, body = detailPage),
            ),
        )

        val page = harness.source.searchByGenre("Cómic erótico", "popularity_dsc", 0)

        assertEquals(2, harness.requests.size)
        assertNull(harness.requests.last().url.queryParameter("sort_by"))
        assertNull(harness.requests.last().url.queryParameter("limit"))
        assertEquals("9", page.results.single().biblionumber)
        assertEquals(false, page.hasNextPage)
        assertEquals(1, page.totalCount)
    }

    @Test
    fun `searchByGenre failures are SourceException`() = runTest {
        for (canned in listOf(Canned(500), Canned(302, location = "/cgi-bin/koha/errors/404.pl"))) {
            val harness = Harness(listOf(canned))

            assertFailsWith<SourceException> {
                harness.source.searchByGenre("Cómic manga", "popularity_dsc", 0)
            }
            assertEquals(1, harness.requests.size)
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
