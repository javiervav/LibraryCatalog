package com.javiervav.librarycatalog.data.cover

import java.security.MessageDigest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

class RedeCoverResponseInterceptorTest {

    private val redeUrl = redeLocalCoverUrl("1567555")
    private val failed = FailedCoverUrls()
    private var reached = 0
    private var behind: (Interceptor.Chain) -> Response =
        { reply(it.request(), 200, "image/png; charset=ISO-8859-1", ByteArray(44_950)) }

    private fun client(interceptor: CoverResponseInterceptor = CoverResponseInterceptor(failed)) =
        OkHttpClient.Builder()
            .addInterceptor(interceptor)
            .addInterceptor { chain ->
                reached++
                behind(chain)
            }
            .build()

    private fun reply(request: Request, code: Int, contentType: String?, body: ByteArray): Response =
        Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("stub")
            .apply { if (contentType != null) header("Content-Type", contentType) }
            .body(body.toResponseBody(null))
            .build()

    private fun get(url: String = redeUrl, client: OkHttpClient = client()): Response =
        client.newCall(Request.Builder().url(url).build()).execute()

    private fun assertNoCover(response: Response) {
        assertEquals(404, response.code)
        assertEquals("No cover", response.message)
        assertEquals(0, response.body.bytes().size)
    }

    private fun md5(bytes: ByteArray) =
        MessageDigest.getInstance("MD5").digest(bytes).joinToString("") { "%02x".format(it) }

    @Test
    fun `real png of the Rede passes and is not recorded`() {
        val response = get()
        assertEquals(200, response.code)
        assertEquals(44_950, response.body.bytes().size)
        assertFalse(failed.contains(redeUrl))
    }

    @Test
    fun `43 byte gif is no cover and recorded`() {
        behind = { reply(it.request(), 200, "image/gif", ByteArray(43)) }
        assertNoCover(get())
        assertTrue(failed.contains(redeUrl))
    }

    @Test
    fun `1023 bytes is no cover and 1024 passes`() {
        behind = { reply(it.request(), 200, "image/png", ByteArray(1_023)) }
        assertNoCover(get())
        assertTrue(failed.contains(redeUrl))

        val localFailed = FailedCoverUrls()
        behind = { reply(it.request(), 200, "image/png", ByteArray(1_024)) }
        assertEquals(200, get(client = client(CoverResponseInterceptor(localFailed))).code)
        assertFalse(localFailed.contains(redeUrl))
    }

    @Test
    fun `404, 302, html and over 1 MB are no cover`() {
        val cases = listOf(
            Triple(404, "image/png", 44_950),
            Triple(302, "image/png", 0),
            Triple(200, "text/html", 5_000),
            Triple(200, "image/png", 1024 * 1024 + 1),
        )
        for ((code, type, size) in cases) {
            val localFailed = FailedCoverUrls()
            behind = { reply(it.request(), code, type, ByteArray(size)) }
            assertNoCover(get(client = client(CoverResponseInterceptor(localFailed))))
            assertTrue(localFailed.contains(redeUrl), "$code $type $size")
        }
    }

    @Test
    fun `failed url of the Rede does not reach the next interceptor`() {
        failed.add(redeUrl)
        assertNoCover(get())
        assertEquals(0, reached)
    }

    @Test
    fun `other urls of the Rede host and http do not reach the next interceptor`() {
        val base = "https://catalogo-rbgalicia.xunta.gal/cgi-bin/koha/"
        assertNoCover(get(base + "opac-search.pl?q=batman"))
        assertNoCover(get(base + "opac-image.pl?biblionumber=1567555"))
        assertNoCover(get(redeUrl.replace("https://", "http://")))
        assertEquals(0, reached)
    }

    @Test
    fun `filler rule is only for CEGAL`() {
        val filler = ByteArray(3_963) { (it % 7).toByte() }
        // Rede response with the test filler's size and md5 passes.
        behind = { reply(it.request(), 200, "image/gif", filler) }
        val interceptor = CoverResponseInterceptor(failed, fillerSize = 3_963, fillerMd5 = md5(filler))
        assertEquals(200, get(client = client(interceptor)).code)
        assertFalse(failed.contains(redeUrl))
    }

    @Test
    fun `small size rule is not for CEGAL`() {
        val cegalUrl = cegalCoverUrl("9788496874213")
        behind = { reply(it.request(), 200, "image/gif", ByteArray(500)) }
        assertEquals(200, get(cegalUrl).code)
        assertFalse(failed.contains(cegalUrl))
    }
}
