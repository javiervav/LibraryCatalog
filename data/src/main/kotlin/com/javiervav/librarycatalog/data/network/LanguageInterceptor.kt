package com.javiervav.librarycatalog.data.network

import okhttp3.Interceptor
import okhttp3.Response

/** Forces the OPAC interface language by setting `language=es-ES` on every request (ADR-007). */
internal object LanguageInterceptor : Interceptor {

    const val PARAMETER = "language"
    const val LANGUAGE = "es-ES"

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url.newBuilder().setQueryParameter(PARAMETER, LANGUAGE).build()
        return chain.proceed(request.newBuilder().url(url).build())
    }
}
