package com.javiervav.librarycatalog.data.cover

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

/** GIF application-extension cleaning of CoverResponseInterceptor (ADR-053, C15). No network. */
class GifCoverResponseInterceptorTest {

    private val isbn = "9788410287433"
    private val cegalUrl = cegalCoverUrl(isbn)
    private val abeUrl = abeBooksCoverUrl(isbn)
    private val redeUrl = redeLocalCoverUrl("2181928")
    private val failed = FailedCoverUrls()
    private val requested = mutableListOf<String>()
    private var cegalReply: (Request) -> Response = { error("not set") }
    private var abeReply: (Request) -> Response = { error("not set") }
    private var redeReply: (Request) -> Response = { error("not set") }

    private fun payload(size: Int) = ByteArray(size) { (it % 251).toByte() }

    private fun withExtensions(): ByteArray =
        SyntheticGif()
            .application("ImageMagick", payload(300))
            .application("MGK8BIM0000", payload(700))
            .graphicControl().image().trailer().build()

    private fun reply(request: Request, contentType: String, body: ByteArray, vararg headers: Pair<String, String>): Response =
        Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("stub")
            .header("Content-Type", contentType)
            .apply { headers.forEach { (k, v) -> header(k, v) } }
            .body(body.toResponseBody(contentType.toMediaType()))
            .build()

    private fun get(url: String = cegalUrl): Response {
        val client = OkHttpClient.Builder()
            .addInterceptor(CoverResponseInterceptor(failed, abeBooksEnabled = true))
            .addInterceptor { chain ->
                val request = chain.request()
                val u = request.url.toString()
                requested += u
                when {
                    u.startsWith(ABEBOOKS_COVER_PREFIX) -> abeReply(request)
                    u.startsWith(REDE_LOCAL_COVER_PREFIX) -> redeReply(request)
                    else -> cegalReply(request)
                }
            }
            .build()
        return client.newCall(Request.Builder().url(url).build()).execute()
    }

    @Test
    fun `cegal gif with application extensions is cleaned and headers are kept`() {
        val original = withExtensions()
        assertTrue(original.size >= 1_024)
        cegalReply = {
            reply(it, "image/gif", original, "Cache-Control" to "max-age=15552000", "ETag" to "\"abc\"",
                "Content-Length" to original.size.toString())
        }
        val response = get()
        val expected = stripGifApplicationExtensions(original)
        assertNotEquals(original.size, expected.size)
        assertEquals(200, response.code)
        assertEquals("image/gif", response.body.contentType().toString())
        assertEquals(listOf(expected.size.toString()), response.headers("Content-Length"))
        assertEquals("max-age=15552000", response.header("Cache-Control"))
        assertEquals("\"abc\"", response.header("ETag"))
        assertContentEquals(expected, response.body.bytes())
        assertEquals(listOf(cegalUrl), requested)
        assertFalse(failed.contains(cegalUrl))
    }

    @Test
    fun `cegal gif without application extensions is identical`() {
        val original = SyntheticGif().graphicControl().comment("x").image().trailer().build()
        cegalReply = { reply(it, "image/gif", original, "ETag" to "\"abc\"", "Content-Length" to original.size.toString()) }
        val response = get()
        assertEquals(listOf(original.size.toString()), response.headers("Content-Length"))
        assertEquals("\"abc\"", response.header("ETag"))
        assertContentEquals(original, response.body.bytes())
        assertEquals(listOf(cegalUrl), requested)
    }

    @Test
    fun `truncated cegal gif is returned intact as a cover`() {
        val truncated = withExtensions().let { it.copyOf(it.size - 4) }
        cegalReply = { reply(it, "image/gif", truncated) }
        val response = get()
        assertEquals(200, response.code)
        assertContentEquals(truncated, response.body.bytes())
        assertEquals(listOf(cegalUrl), requested)
        assertFalse(failed.contains(cegalUrl))
    }

    @Test
    fun `cegal jpeg is intact`() {
        val jpeg = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte()) + ByteArray(5_000)
        cegalReply = { reply(it, "image/jpeg", jpeg) }
        assertContentEquals(jpeg, get().body.bytes())
    }

    @Test
    fun `abebooks gif with application extensions is not cleaned`() {
        val gif = withExtensions()
        cegalReply = { reply(it, "image/gif", ByteArray(3_963)).newBuilder().code(404).build() }
        abeReply = { reply(it, "image/gif", gif) }
        val response = get()
        assertEquals(200, response.code)
        assertContentEquals(gif, response.body.bytes())
        assertEquals(listOf(cegalUrl, abeUrl), requested)
    }

    @Test
    fun `rede gif with application extensions is not cleaned`() {
        val gif = withExtensions()
        redeReply = { reply(it, "image/gif", gif) }
        val response = get(redeUrl)
        assertEquals(200, response.code)
        assertContentEquals(gif, response.body.bytes())
        assertEquals(listOf(redeUrl), requested)
    }
}
