package com.javiervav.librarycatalog.data.cover

import okhttp3.Interceptor
import okhttp3.Response

/**
 * OkHttp network interceptor of the image client (ADR-051, point 7). The Rede sends its covers
 * with headers that forbid caching; this makes the HTTP cache keep them for 30 days. Network
 * interceptors do not run for cached responses and the cache stores the response as rewritten
 * here. Only 200 image responses (Content-Type starting with "image/") of the Rede are touched
 * (also the 43-byte "no cover" GIF, which the application interceptor still turns into
 * "no cover").
 */
internal class LocalCoverCacheInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)
        val isRedeImage = request.url.toString().startsWith(REDE_LOCAL_COVER_PREFIX) &&
            response.code == 200 &&
            response.header("Content-Type")?.startsWith("image/") == true
        if (!isRedeImage) return response
        return response.newBuilder()
            .removeHeader("Expires")
            .removeHeader("Pragma")
            .header("Cache-Control", "max-age=$REDE_COVER_MAX_AGE_SECONDS")
            .build()
    }
}
