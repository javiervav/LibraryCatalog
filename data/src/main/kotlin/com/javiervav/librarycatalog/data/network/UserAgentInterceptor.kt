package com.javiervav.librarycatalog.data.network

import okhttp3.Interceptor
import okhttp3.Response

/** Identifies the app on every request with a fixed `User-Agent`, without contact data (ADR-007). */
internal class UserAgentInterceptor(private val userAgent: String) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder().header("User-Agent", userAgent).build()
        return chain.proceed(request)
    }

    companion object {
        /** Builds `LibraryCatalog/{versionName} (Android {androidVersion})`. */
        fun format(versionName: String, androidVersion: String): String =
            "LibraryCatalog/$versionName (Android $androidVersion)"
    }
}
