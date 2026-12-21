package com.javiervav.librarycatalog.data.cover

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

class LocalCoverCacheInterceptorTest {

    private val redeUrl = redeLocalCoverUrl("1567555")
    private val expires = "Thu, 19 Nov 1981 08:52:00 GMT"
    private var behind: (Interceptor.Chain) -> Response = { error("not set") }

    private val client = OkHttpClient.Builder()
        .addInterceptor(LocalCoverCacheInterceptor())
        .addInterceptor { behind(it) }
        .build()

    private fun reply(
        request: Request,
        code: Int,
        contentType: String,
        body: ByteArray,
        extra: Map<String, String> = emptyMap(),
    ): Response =
        Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("stub")
            .header("Content-Type", contentType)
            .header("Content-Length", body.size.toString())
            .apply { extra.forEach { (k, v) -> header(k, v) } }
            .body(body.toResponseBody(null))
            .build()

    private fun get(url: String = redeUrl): Response =
        client.newCall(Request.Builder().url(url).build()).execute()

    @Test
    fun `constants are 30 days and 1024 bytes`() {
        assertEquals(30L * 86_400, REDE_COVER_MAX_AGE_SECONDS)
        assertEquals(2_592_000L, REDE_COVER_MAX_AGE_SECONDS)
        assertEquals(1_024, REDE_MIN_COVER_BYTES)
    }

    @Test
    fun `Rede png gets max-age and loses Expires and Pragma`() {
        val body = ByteArray(2_000) { 7 }
        behind = {
            reply(it.request(), 200, "image/png", body, mapOf("Expires" to expires, "Pragma" to "no-cache"))
        }
        val response = get()
        assertEquals("max-age=2592000", response.header("Cache-Control"))
        assertEquals(listOf("max-age=2592000"), response.headers("Cache-Control"))
        assertNull(response.header("Expires"))
        assertNull(response.header("Pragma"))
        assertEquals("image/png", response.header("Content-Type"))
        assertEquals("2000", response.header("Content-Length"))
        assertEquals(body.toList(), response.body.bytes().toList())
    }

    @Test
    fun `existing Cache-Control is replaced by a single value`() {
        behind = { reply(it.request(), 200, "image/png", ByteArray(2_000), mapOf("Cache-Control" to "no-cache")) }
        assertEquals(listOf("max-age=2592000"), get().headers("Cache-Control"))
    }

    @Test
    fun `43 byte gif of the Rede is rewritten too`() {
        behind = { reply(it.request(), 200, "image/gif", ByteArray(43), mapOf("Expires" to expires)) }
        val response = get()
        assertEquals("max-age=2592000", response.header("Cache-Control"))
        assertNull(response.header("Expires"))
    }

    @Test
    fun `Rede 404 and html are untouched`() {
        behind = { reply(it.request(), 404, "image/png", ByteArray(10), mapOf("Expires" to expires)) }
        assertEquals(expires, get().header("Expires"))
        behind = { reply(it.request(), 200, "text/html", ByteArray(10), mapOf("Expires" to expires)) }
        val html = get()
        assertEquals(expires, html.header("Expires"))
        assertNull(html.header("Cache-Control"))
    }

    @Test
    fun `CEGAL response is untouched`() {
        behind = {
            reply(it.request(), 200, "image/gif", ByteArray(5_000), mapOf("Cache-Control" to "public, max-age=60"))
        }
        val response = get(cegalCoverUrl("9788496874213"))
        assertEquals("public, max-age=60", response.header("Cache-Control"))
    }

    @Test
    fun `AbeBooks response is untouched`() {
        behind = {
            reply(
                it.request(), 200, "image/jpeg", ByteArray(25_767),
                mapOf("Cache-Control" to "max-age=630720000,public"),
            )
        }
        val response = get("https://pictures.abebooks.com/isbn/9788498140620-us.jpg")
        assertEquals(listOf("max-age=630720000,public"), response.headers("Cache-Control"))
    }
}
