package com.javiervav.librarycatalog.data.cover

import com.javiervav.librarycatalog.data.model.ABEBOOKS_COVERS_ENABLED
import com.javiervav.librarycatalog.data.model.COVERS_ENABLED
import java.io.IOException
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

private const val MAX_COVER_BYTES = 1L * 1024 * 1024
internal const val CEGAL_FILLER_SIZE_BYTES = 3_963
internal const val CEGAL_FILLER_MD5 = "9d8c20e7b08c5f398d82cbd4f1a55d97"
private const val NOT_FOUND = 404

/**
 * OkHttp application interceptor of the image client (ADR-048). Being an application interceptor,
 * it also filters responses served from the HTTP cache. Anything that is not a real cover becomes
 * a synthetic "no cover" response, which the image loader turns into an error (the UI then draws
 * its own placeholder). Sources: CEGAL, with AbeBooks as its only fallback (ADR-052), and the
 * Rede (each with its own rule).
 */
internal class CoverResponseInterceptor(
    private val failed: FailedCoverUrls,
    // Parameters only so tests can exercise the hash branch (the real filler file is not in the
    // repository) and the AbeBooks switch; production always uses the defaults (ADR-048, point 6).
    private val fillerSize: Int = CEGAL_FILLER_SIZE_BYTES,
    private val fillerMd5: String = CEGAL_FILLER_MD5,
    private val abeBooksEnabled: Boolean = COVERS_ENABLED && ABEBOOKS_COVERS_ENABLED,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url.toString()

        // An AbeBooks URL as input is "no cover": only this interceptor creates it.
        return when {
            url.startsWith(CEGAL_COVER_PREFIX) -> interceptCegal(chain, request, url)
            url.startsWith(REDE_LOCAL_COVER_PREFIX) -> interceptRede(chain, request, url)
            else -> noCover(request)
        }
    }

    private fun interceptRede(chain: Interceptor.Chain, request: Request, url: String): Response {
        if (failed.contains(url)) return noCover(request)
        return fetch(chain, request, url) { isRedeCover(it) } ?: noCover(request)
    }

    private fun interceptCegal(chain: Interceptor.Chain, request: Request, url: String): Response {
        if (!failed.contains(url)) {
            // An IOException here is rethrown by fetch: no fallback (ADR-052, point 7).
            fetch(chain, request, url) { isCegalCover(it) }?.let { return withoutGifExtensions(it) }
        }
        if (!abeBooksEnabled || chain.call().isCanceled()) return noCover(request)
        val isbn13 = isbn13FromCegalCoverUrl(url) ?: return noCover(request)
        val abeBooksUrl = abeBooksCoverUrl(isbn13)
        if (failed.contains(abeBooksUrl)) return noCover(request)
        val abeBooksRequest = request.newBuilder().url(abeBooksUrl).build()
        return fetch(chain, abeBooksRequest, abeBooksUrl) { isAbeBooksCover(it) } ?: noCover(request)
    }

    /**
     * Proceeds with [toSend]; returns the response if [isCover] accepts it, else closes it, records
     * [url] as failed and returns null. An IOException is recorded (unless the call was cancelled)
     * and rethrown.
     */
    private fun fetch(
        chain: Interceptor.Chain,
        toSend: Request,
        url: String,
        isCover: (Response) -> Boolean,
    ): Response? {
        val response = try {
            chain.proceed(toSend)
        } catch (e: IOException) {
            // A cancellation (the row left the screen) is not a failure.
            if (!chain.call().isCanceled()) failed.add(url)
            throw e
        }
        val accepted = try {
            isCover(response)
        } catch (e: IOException) {
            response.close()
            if (!chain.call().isCanceled()) failed.add(url)
            throw e
        }
        if (!accepted) {
            response.close()
            failed.add(url)
            return null
        }
        return response
    }

    /** Common rules: 200, an image content type, at most 1 MB. Returns the peeked body, or null if a rule fails. */
    private fun commonBody(response: Response): ByteArray? {
        if (response.code != 200) return null
        val contentType = response.header("Content-Type") ?: return null
        if (!contentType.startsWith("image/")) return null
        val bytes = response.peekBody(MAX_COVER_BYTES + 1).bytes()
        return if (bytes.size > MAX_COVER_BYTES) null else bytes
    }

    private fun isRedeCover(response: Response): Boolean {
        // The Rede answers 200 image/gif of 43 bytes when a record has no cover (ADR-051, point 6).
        val bytes = commonBody(response) ?: return false
        return bytes.size >= REDE_MIN_COVER_BYTES
    }

    private fun isAbeBooksCover(response: Response): Boolean {
        val bytes = commonBody(response) ?: return false
        return bytes.size >= ABEBOOKS_MIN_COVER_BYTES
    }

    private fun isCegalCover(response: Response): Boolean {
        val bytes = commonBody(response) ?: return false
        // Size first, hash only when the size matches (ADR-048, point 6).
        return !(bytes.size == fillerSize && md5Hex(bytes) == fillerMd5)
    }

    /**
     * Drops the GIF application extensions from an accepted CEGAL response (ADR-053). The body was
     * already accepted (at most 1 MB), so peeking it whole is safe. The HTTP cache below keeps the
     * original; an unchanged result leaves the response untouched.
     */
    private fun withoutGifExtensions(response: Response): Response {
        val original = response.peekBody(MAX_COVER_BYTES + 1).bytes()
        val stripped = stripGifApplicationExtensions(original)
        if (stripped === original) return response
        val body = response.body
        val clean = response.newBuilder()
            .body(stripped.toResponseBody(body.contentType()))
            .header("Content-Length", stripped.size.toString())
            .build()
        response.close()
        return clean
    }

    private fun md5Hex(bytes: ByteArray): String =
        java.security.MessageDigest.getInstance("MD5").digest(bytes)
            .joinToString("") { "%02x".format(it) }

    private fun noCover(request: Request): Response =
        Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(NOT_FOUND)
            .message("No cover")
            .body("".toResponseBody(null))
            .build()
}
