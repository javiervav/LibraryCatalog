package com.javiervav.librarycatalog.data.network

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import okhttp3.Request

class InterceptorsTest {

    private fun request(url: String) = Request.Builder().url(url).build()

    @Test
    fun `language interceptor adds the language parameter`() {
        val chain = FakeChain(request("https://example.org/cgi-bin/koha/opac-search.pl?q=dragon"))

        LanguageInterceptor.intercept(chain)

        val url = assertNotNull(chain.proceeded).url
        assertEquals("es-ES", url.queryParameter("language"))
        assertEquals("dragon", url.queryParameter("q"))
    }

    @Test
    fun `language interceptor replaces an existing language parameter`() {
        val chain = FakeChain(request("https://example.org/opac-detail.pl?language=en&biblionumber=1"))

        LanguageInterceptor.intercept(chain)

        val url = assertNotNull(chain.proceeded).url
        assertEquals(listOf("es-ES"), url.queryParameterValues("language"))
        assertEquals("1", url.queryParameter("biblionumber"))
    }

    @Test
    fun `user agent interceptor sets the header`() {
        val chain = FakeChain(request("https://example.org/"))

        UserAgentInterceptor("LibraryCatalog/1.0 (Android 15)").intercept(chain)

        assertEquals("LibraryCatalog/1.0 (Android 15)", assertNotNull(chain.proceeded).header("User-Agent"))
    }

    @Test
    fun `user agent interceptor replaces an existing header`() {
        val original = Request.Builder().url("https://example.org/").header("User-Agent", "other").build()
        val chain = FakeChain(original)

        UserAgentInterceptor("LibraryCatalog/1.0 (Android 15)").intercept(chain)

        assertEquals(
            listOf("LibraryCatalog/1.0 (Android 15)"),
            assertNotNull(chain.proceeded).headers("User-Agent"),
        )
    }

    @Test
    fun `user agent format contains only app name and versions`() {
        assertEquals("LibraryCatalog/1.2 (Android 16)", UserAgentInterceptor.format("1.2", "16"))
    }
}
