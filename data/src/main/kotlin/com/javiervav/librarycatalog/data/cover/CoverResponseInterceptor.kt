package com.javiervav.librarycatalog.data.cover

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
 * a synthetic "no cover" response (two allowed sources: CEGAL and the Rede, each with its own rule), which the image loader turns into an error (the UI then draws
 * its own placeholder).
 */
internal class CoverResponseInterceptor(
    private val failed: FailedCoverUrls,
    // Parameters only so tests can exercise the hash branch (the real filler file is not in the
    // repository); production always uses the defaults (ADR-048, point 6).
    private val fillerSize: Int = CEGAL_FILLER_SIZE_BYTES,
    private val fillerMd5: String = CEGAL_FILLER_MD5,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url.toString()

        val isCegal = url.startsWith(CEGAL_COVER_PREFIX)
        val isRede = url.startsWith(REDE_LOCAL_COVER_PREFIX)
        if (!isCegal && !isRede) return noCover(request)
        if (failed.contains(url)) return noCover(request)

        val response = try {
            chain.proceed(request)
        } catch (e: IOException) {
            // A cancellation (the row left the screen) is not a failure.
            if (!chain.call().isCanceled()) failed.add(url)
            throw e
        }

        val isCover = try {
            isRealCover(response, isRede)
        } catch (e: IOException) {
            response.close()
            if (!chain.call().isCanceled()) failed.add(url)
            throw e
        }
        if (!isCover) {
            response.close()
            failed.add(url)
            return noCover(request)
        }
        return response
    }

    private fun isRealCover(response: Response, isRede: Boolean): Boolean {
        if (response.code != 200) return false
        val contentType = response.header("Content-Type") ?: return false
        if (!contentType.startsWith("image/")) return false
        val bytes = response.peekBody(MAX_COVER_BYTES + 1).bytes()
        if (bytes.size > MAX_COVER_BYTES) return false
        if (isRede) {
            // The Rede answers 200 image/gif of 43 bytes when a record has no cover (ADR-051, point 6).
            return bytes.size >= REDE_MIN_COVER_BYTES
        }
        // Size first, hash only when the size matches (ADR-048, point 6).
        if (bytes.size == fillerSize && md5Hex(bytes) == fillerMd5) return false
        return true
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
