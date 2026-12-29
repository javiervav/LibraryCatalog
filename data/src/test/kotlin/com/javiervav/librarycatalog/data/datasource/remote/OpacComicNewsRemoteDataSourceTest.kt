package com.javiervav.librarycatalog.data.datasource.remote

import com.javiervav.librarycatalog.data.di.AppInfo
import com.javiervav.librarycatalog.data.di.DataModule
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

/**
 * Simulated responses only: a canned application interceptor is added after those of the app
 * client, so no request leaves the JVM and the recorded ones are those that would go on the wire.
 */
class OpacComicNewsRemoteDataSourceTest {

    private fun fixture(name: String): String =
        checkNotNull(javaClass.classLoader?.getResourceAsStream(name)) { "Missing $name" }
            .use { it.readBytes().toString(Charsets.UTF_8) }

    private class Harness(
        code: Int = 200,
        body: String = "",
        contentType: String = "text/html; charset=UTF-8",
        location: String? = null,
    ) {
        val requests = mutableListOf<Request>()
        private val terminal = Interceptor { chain ->
            requests += chain.request()
            Response.Builder()
                .request(chain.request())
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message("canned")
                .apply { if (location != null) header("Location", location) }
                .body(body.toResponseBody(contentType.toMediaType()))
                .build()
        }
        val client = DataModule.provideOkHttpClient(AppInfo("1.0", "16"))
            .newBuilder()
            .addInterceptor(terminal)
            .build()
        val source = OpacComicNewsRemoteDataSource(client, Dispatchers.Unconfined)
    }

    @Test
    fun `list page URL asks for list 681, newest first, with a 1-based page`() {
        assertEquals(
            "https://catalogo-rbgalicia.xunta.gal/cgi-bin/koha/opac-shelves.pl" +
                "?op=view&shelfnumber=681&sortfield=dateadded&direction=desc&page=2",
            comicNewsPageUrl(2).toString(),
        )
    }

    @Test
    fun `RSS URL asks for the feed of list 681`() {
        assertEquals(
            "https://catalogo-rbgalicia.xunta.gal/cgi-bin/koha/opac-shelves.pl?op=view&shelfnumber=681&rss=1",
            comicNewsRssUrl().toString(),
        )
    }

    @Test
    fun `getPage sends one request with language and parses the page`() = runTest {
        val harness = Harness(body = fixture("comic-news-page-1.html"))

        val page = harness.source.getPage(1)

        val url = harness.requests.single().url
        assertEquals("/cgi-bin/koha/opac-shelves.pl", url.encodedPath)
        assertEquals("1", url.queryParameter("page"))
        assertEquals("es-ES", url.queryParameter("language"))
        assertEquals(20, page.rows.size)
        assertEquals(true, page.hasNextPage)
    }

    @Test
    fun `getAllIds accepts the RSS served as text html`() = runTest {
        val harness = Harness(body = fixture("comic-news-rss.xml"), contentType = "text/html; charset=UTF-8")

        val ids = harness.source.getAllIds()

        val url = harness.requests.single().url
        assertEquals("1", url.queryParameter("rss"))
        assertEquals("es-ES", url.queryParameter("language"))
        assertEquals(83, ids.size)
        assertEquals("2194269", ids.first())
        assertEquals("2212794", ids.last())
    }

    @Test
    fun `HTTP 500 is a SourceException`() = runTest {
        assertFailsWith<SourceException> { Harness(code = 500).source.getPage(1) }
        assertFailsWith<SourceException> { Harness(code = 500).source.getAllIds() }
    }

    @Test
    fun `a redirect is a SourceException and is not followed`() = runTest {
        val location = "/cgi-bin/koha/errors/404.pl"
        val pageHarness = Harness(code = 302, location = location)
        val rssHarness = Harness(code = 302, location = location)

        assertFailsWith<SourceException> { pageHarness.source.getPage(1) }
        assertFailsWith<SourceException> { rssHarness.source.getAllIds() }
        assertEquals(1, pageHarness.requests.size)
        assertEquals(1, rssHarness.requests.size)
        // The canned interceptor ends the chain before OkHttp could follow, so check the client.
        assertEquals(false, pageHarness.client.followRedirects)
        assertEquals(false, rssHarness.client.followRedirects)
    }

    @Test
    fun `the notice of a withdrawn list is a ListUnavailableException`() = runTest {
        val body = """<html><body><div id="usershelves"><div class="alert alert-danger">Gone</div></div></body></html>"""

        assertFailsWith<ListUnavailableException> { Harness(body = body).source.getPage(1) }
    }

    @Test
    fun `IOException propagates`() = runTest {
        val client = DataModule.provideOkHttpClient(AppInfo("1.0", "16"))
            .newBuilder()
            .addInterceptor(Interceptor { throw IOException("offline") })
            .build()
        val source = OpacComicNewsRemoteDataSource(client, Dispatchers.Unconfined)

        assertFailsWith<IOException> { source.getPage(1) }
        assertFailsWith<IOException> { source.getAllIds() }
    }
}
