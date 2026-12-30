package com.javiervav.librarycatalog.data.cover

import java.io.IOException
import java.security.MessageDigest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

// The C5 cases run with the AbeBooks fallback off (C14, Minor); the fallback has its own test
// class.
class CoverResponseInterceptorTest {

    private val coverUrl = cegalCoverUrl("9788496874213")
    private val failed = FailedCoverUrls()
    private var reached = 0

    /** What the stub behind the interceptor does; it never touches the network. */
    private var behind: (Interceptor.Chain) -> Response = {
        reply(it.request(), 200, "image/gif", ByteArray(30_000))
    }

    private fun interceptor(
        failedUrls: FailedCoverUrls = failed,
        fillerMd5: String = CEGAL_FILLER_MD5,
        fillerSize: Int = CEGAL_FILLER_SIZE_BYTES,
    ) = CoverResponseInterceptor(failedUrls, fillerSize, fillerMd5, abeBooksEnabled = false)

    private fun client(interceptor: CoverResponseInterceptor = interceptor()) =
        OkHttpClient.Builder()
            .addInterceptor(interceptor)
            .addInterceptor { chain ->
                reached++
                behind(chain)
            }
            .build()

    private fun reply(
        request: Request,
        code: Int,
        contentType: String?,
        body: ByteArray,
    ): Response =
        Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("stub")
            .apply { if (contentType != null) header("Content-Type", contentType) }
            .body(body.toResponseBody(null))
            .build()

    private fun get(url: String = coverUrl, client: OkHttpClient = client()): Response =
        client.newCall(Request.Builder().url(url).build()).execute()

    private fun assertNoCover(response: Response) {
        assertEquals(404, response.code)
        assertEquals("No cover", response.message)
        assertEquals(0, response.body.bytes().size)
    }

    private fun md5(bytes: ByteArray) =
        MessageDigest.getInstance("MD5").digest(bytes).joinToString("") { "%02x".format(it) }

    @Test
    fun `valid cover passes untouched`() {
        val response = get()
        assertEquals(200, response.code)
        assertEquals(30_000, response.body.bytes().size)
        assertEquals(1, reached)
        assertFalse(failed.contains(coverUrl))
    }

    @Test
    fun `filler with the expected size and hash is no cover and is recorded`() {
        val filler = ByteArray(3_963) { (it % 7).toByte() }
        behind = { reply(it.request(), 200, "image/gif", filler) }
        val interceptor = interceptor(fillerSize = 3_963, fillerMd5 = md5(filler))
        assertNoCover(get(client = client(interceptor)))
        assertTrue(failed.contains(coverUrl))
    }

    @Test
    fun `size equal to the filler but another hash passes`() {
        behind = { reply(it.request(), 200, "image/gif", ByteArray(3_963)) }
        val response = get()
        assertEquals(200, response.code)
        assertFalse(failed.contains(coverUrl))
    }

    @Test
    fun `same hash but another size is not filler`() {
        val body = ByteArray(100)
        behind = { reply(it.request(), 200, "image/gif", body) }
        val interceptor = interceptor(fillerSize = 3_963, fillerMd5 = md5(body))
        assertEquals(200, get(client = client(interceptor)).code)
    }

    @Test
    fun `default constants are the ones of ADR-048`() {
        assertEquals(3_963, CEGAL_FILLER_SIZE_BYTES)
        assertEquals("9d8c20e7b08c5f398d82cbd4f1a55d97", CEGAL_FILLER_MD5)
    }

    @Test
    fun `non 200 codes are no cover and recorded`() {
        for (code in listOf(403, 404, 301, 500)) {
            val localFailed = FailedCoverUrls()
            behind = { reply(it.request(), code, "image/gif", ByteArray(30_000)) }
            assertNoCover(get(client = client(interceptor(localFailed))))
            assertTrue(localFailed.contains(coverUrl), "code $code")
        }
    }

    @Test
    fun `html content type is no cover`() {
        behind = { reply(it.request(), 200, "text/html", ByteArray(30_000)) }
        assertNoCover(get())
        assertTrue(failed.contains(coverUrl))
    }

    @Test
    fun `missing content type is no cover`() {
        behind = { reply(it.request(), 200, null, ByteArray(30_000)) }
        assertNoCover(get())
    }

    @Test
    fun `body over 1 MB is no cover but exactly 1 MB passes`() {
        behind = { reply(it.request(), 200, "image/jpeg", ByteArray(1024 * 1024 + 1)) }
        assertNoCover(get())
        assertTrue(failed.contains(coverUrl))

        val localFailed = FailedCoverUrls()
        behind = { reply(it.request(), 200, "image/jpeg", ByteArray(1024 * 1024)) }
        assertEquals(200, get(client = client(interceptor(localFailed))).code)
    }

    @Test
    fun `already failed url is no cover without reaching the next interceptor`() {
        failed.add(coverUrl)
        assertNoCover(get())
        assertEquals(0, reached)
    }

    @Test
    fun `failure in this run is not repeated`() {
        behind = { reply(it.request(), 404, "image/gif", ByteArray(0)) }
        assertNoCover(get())
        assertEquals(1, reached)
        assertNoCover(get())
        assertEquals(1, reached)
    }

    @Test
    fun `other host is no cover without reaching the next interceptor`() {
        assertNoCover(get("https://example.com/imagenes/marcadas/9788496/978849687421.gif"))
        assertEquals(0, reached)
    }

    @Test
    fun `http scheme is no cover without reaching the next interceptor`() {
        assertNoCover(get("http://static.cegal.es/imagenes/marcadas/9788496/978849687421.gif"))
        assertEquals(0, reached)
    }

    @Test
    fun `other path on the cover host is no cover without reaching the next interceptor`() {
        assertNoCover(get("https://static.cegal.es/otra/9788496/978849687421.gif"))
        assertEquals(0, reached)
    }

    @Test
    fun `IOException is rethrown and the url recorded`() {
        val boom = IOException("no network")
        behind = { throw boom }
        val thrown = assertFailsWith<IOException> { get() }
        assertSame(boom, thrown)
        assertTrue(failed.contains(coverUrl))
    }

    @Test
    fun `cancellation is rethrown but not recorded`() {
        behind = { chain ->
            chain.call().cancel()
            throw IOException("Canceled")
        }
        assertFailsWith<IOException> { get() }
        assertFalse(failed.contains(coverUrl))
    }

    @Test
    fun `synthetic response carries the original request`() {
        behind = { reply(it.request(), 404, "image/gif", ByteArray(0)) }
        val response = get()
        assertEquals(coverUrl, response.request.url.toString())
    }
}
