package com.javiervav.librarycatalog.data.cover

import java.io.IOException
import java.security.MessageDigest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

/** AbeBooks fallback of CoverResponseInterceptor (ADR-052, C14). No network. */
class AbeBooksCoverResponseInterceptorTest {

    private val cegalUrl = cegalCoverUrl("9788498140620")
    private val abeUrl = "https://pictures.abebooks.com/isbn/9788498140620-us.jpg"
    private val filler = ByteArray(3_963) { (it % 7).toByte() }
    private var failed = FailedCoverUrls()
    private val requested = mutableListOf<String>()
    private val requests = mutableListOf<Request>()
    private var requestCall: okhttp3.Call? = null

    private var cegalReply: (Request) -> Response = { reply(it, 200, "image/gif", ByteArray(74_300)) }
    private var abeReply: (Request) -> Response = { reply(it, 200, "image/jpeg", ByteArray(25_767)) }

    private fun interceptor(enabled: Boolean = true) =
        CoverResponseInterceptor(failed, fillerSize = 3_963, fillerMd5 = md5(filler), abeBooksEnabled = enabled)

    private fun client(enabled: Boolean = true) =
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                // Stands in for UserAgentInterceptor: it sits before the interceptor under test.
                chain.proceed(chain.request().newBuilder().header("User-Agent", "test-agent").build())
            }
            .addInterceptor(interceptor(enabled))
            .addInterceptor { chain ->
                val request = chain.request()
                requested += request.url.toString()
                requests += request
                if (request.url.toString().startsWith(ABEBOOKS_COVER_PREFIX)) abeReply(request) else cegalReply(request)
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

    private fun get(url: String = cegalUrl, client: OkHttpClient = client()): Response =
        client.newCall(Request.Builder().url(url).build()).execute()

    private fun assertNoCover(response: Response) {
        assertEquals(404, response.code)
        assertEquals("No cover", response.message)
        assertEquals(0, response.body.bytes().size)
    }

    private fun md5(bytes: ByteArray) =
        MessageDigest.getInstance("MD5").digest(bytes).joinToString("") { "%02x".format(it) }

    private fun cegalFiller() {
        cegalReply = { reply(it, 200, "image/gif", filler) }
    }

    @Test
    fun `CEGAL cover passes and AbeBooks is not requested`() {
        val response = get()
        assertEquals(200, response.code)
        assertEquals(74_300, response.body.bytes().size)
        assertEquals(listOf(cegalUrl), requested)
        assertFalse(failed.contains(cegalUrl))
    }

    @Test
    fun `CEGAL filler falls back to AbeBooks`() {
        cegalFiller()
        val response = get()
        assertEquals(200, response.code)
        assertEquals(25_767, response.body.bytes().size)
        assertEquals(listOf(cegalUrl, abeUrl), requested)
        assertTrue(failed.contains(cegalUrl))
        assertFalse(failed.contains(abeUrl))
    }

    @Test
    fun `AbeBooks 404 is no cover and both URLs are recorded`() {
        cegalFiller()
        abeReply = { reply(it, 404, null, ByteArray(0)) }
        val response = get()
        assertNoCover(response)
        assertEquals(cegalUrl, response.request.url.toString())
        assertTrue(failed.contains(cegalUrl))
        assertTrue(failed.contains(abeUrl))
    }

    @Test
    fun `CEGAL 404, 302, html and over 1 MB fall back to AbeBooks`() {
        val cases = listOf(
            Triple(404, "image/gif", 0),
            Triple(302, null, 0),
            Triple(200, "text/html", 5_000),
            Triple(200, "image/gif", 1024 * 1024 + 1),
        )
        for ((code, type, size) in cases) {
            requested.clear()
            val localFailed = FailedCoverUrls()
            cegalReply = { reply(it, code, type, ByteArray(size)) }
            val localClient = OkHttpClient.Builder()
                .addInterceptor(CoverResponseInterceptor(localFailed, abeBooksEnabled = true))
                .addInterceptor { chain ->
                    requested += chain.request().url.toString()
                    if (chain.request().url.toString().startsWith(ABEBOOKS_COVER_PREFIX)) {
                        abeReply(chain.request())
                    } else {
                        cegalReply(chain.request())
                    }
                }
                .build()
            val response = get(client = localClient)
            assertEquals(200, response.code, "$code $type $size")
            assertEquals(25_767, response.body.bytes().size)
            assertEquals(listOf(cegalUrl, abeUrl), requested)
            assertTrue(localFailed.contains(cegalUrl))
        }
    }

    @Test
    fun `CEGAL IOException is rethrown without fallback`() {
        val boom = IOException("no network")
        cegalReply = { throw boom }
        val thrown = assertFailsWith<IOException> { get() }
        assertSame(boom, thrown)
        assertTrue(failed.contains(cegalUrl))
        assertEquals(listOf(cegalUrl), requested)
    }

    @Test
    fun `failed CEGAL URL asks only AbeBooks`() {
        failed.add(cegalUrl)
        val response = get()
        assertEquals(200, response.code)
        assertEquals(listOf(abeUrl), requested)
    }

    @Test
    fun `both URLs failed is no cover without reaching the next interceptor`() {
        failed.add(cegalUrl)
        failed.add(abeUrl)
        assertNoCover(get())
        assertTrue(requested.isEmpty())
    }

    @Test
    fun `disabled switch gives no cover and does not ask AbeBooks`() {
        cegalFiller()
        assertNoCover(get(client = client(enabled = false)))
        assertEquals(listOf(cegalUrl), requested)
        assertFalse(failed.contains(abeUrl))
    }

    @Test
    fun `AbeBooks 1023 bytes is no cover and 1024 passes`() {
        cegalFiller()
        abeReply = { reply(it, 200, "image/jpeg", ByteArray(1_023)) }
        assertNoCover(get())
        assertTrue(failed.contains(abeUrl))

        failed = FailedCoverUrls()
        abeReply = { reply(it, 200, "image/jpeg", ByteArray(1_024)) }
        val response = get()
        assertEquals(200, response.code)
        assertFalse(failed.contains(abeUrl))
    }

    @Test
    fun `AbeBooks html, 302 and over 1 MB are no cover`() {
        val cases = listOf(
            Triple(200, "text/html", 5_000),
            Triple(302, null, 0),
            Triple(200, "image/jpeg", 1024 * 1024 + 1),
        )
        for ((code, type, size) in cases) {
            failed = FailedCoverUrls()
            cegalFiller()
            abeReply = { reply(it, code, type, ByteArray(size)) }
            assertNoCover(get())
            assertTrue(failed.contains(abeUrl), "$code $type $size")
        }
    }

    @Test
    fun `AbeBooks IOException is rethrown and recorded`() {
        cegalFiller()
        val boom = IOException("reset")
        abeReply = { throw boom }
        val thrown = assertFailsWith<IOException> { get() }
        assertSame(boom, thrown)
        assertTrue(failed.contains(abeUrl))
    }

    @Test
    fun `cancelled call gives no cover without asking AbeBooks`() {
        cegalReply = { request ->
            val call = requestCall
            call?.cancel()
            reply(request, 200, "image/gif", filler)
        }
        val call = client().newCall(Request.Builder().url(cegalUrl).build())
        requestCall = call
        // OkHttp itself throws "Canceled" after the chain returns; what matters is the fallback.
        assertFailsWith<IOException> { call.execute() }
        assertEquals(listOf(cegalUrl), requested)
        assertFalse(failed.contains(abeUrl))
    }

    @Test
    fun `AbeBooks request keeps the User-Agent and has no Referer`() {
        cegalFiller()
        get().close()
        val abeRequest = requests.last()
        assertEquals(abeUrl, abeRequest.url.toString())
        assertEquals("test-agent", abeRequest.header("User-Agent"))
        assertNull(abeRequest.header("Referer"))
    }

    @Test
    fun `AbeBooks URL as input is no cover without reaching the next interceptor`() {
        assertNoCover(get(abeUrl))
        assertTrue(requested.isEmpty())
    }

    @Test
    fun `Rede no cover does not ask AbeBooks`() {
        val redeUrl = redeLocalCoverUrl("1567555")
        cegalReply = { reply(it, 200, "image/gif", ByteArray(43)) }
        assertNoCover(get(redeUrl))
        assertEquals(listOf(redeUrl), requested)
    }

    @Test
    fun `constants are the ones of ADR-052`() {
        assertEquals(1_024, ABEBOOKS_MIN_COVER_BYTES)
    }
}
