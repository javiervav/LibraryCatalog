package com.javiervav.librarycatalog.data.network

import java.net.Proxy
import java.net.ProxySelector
import java.util.concurrent.TimeUnit
import javax.net.SocketFactory
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLSocketFactory
import javax.net.ssl.X509TrustManager
import okhttp3.Authenticator
import okhttp3.Cache
import okhttp3.Call
import okhttp3.CertificatePinner
import okhttp3.Connection
import okhttp3.ConnectionPool
import okhttp3.CookieJar
import okhttp3.Dns
import okhttp3.EventListener
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response

/** Minimal [Interceptor.Chain] that records the request it is asked to proceed with. */
internal class FakeChain(private val original: Request) : Interceptor.Chain {

    var proceeded: Request? = null
        private set

    override fun request(): Request = original

    override fun proceed(request: Request): Response {
        proceeded = request
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .build()
    }

    override fun connection(): Connection? = null

    override fun call(): Call = throw UnsupportedOperationException()

    override fun connectTimeoutMillis(): Int = 0

    override fun withConnectTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this

    override fun readTimeoutMillis(): Int = 0

    override fun withReadTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this

    override fun writeTimeoutMillis(): Int = 0

    override fun withWriteTimeout(timeout: Int, unit: TimeUnit): Interceptor.Chain = this

    // The members below are not used by the interceptors under test.
    override val followSslRedirects: Boolean get() = throw UnsupportedOperationException()
    override val followRedirects: Boolean get() = throw UnsupportedOperationException()
    override val dns: Dns get() = throw UnsupportedOperationException()
    override val socketFactory: SocketFactory get() = throw UnsupportedOperationException()
    override val retryOnConnectionFailure: Boolean get() = throw UnsupportedOperationException()
    override val authenticator: Authenticator get() = throw UnsupportedOperationException()
    override val cookieJar: CookieJar get() = throw UnsupportedOperationException()
    override val cache: Cache? get() = throw UnsupportedOperationException()
    override val proxy: Proxy? get() = throw UnsupportedOperationException()
    override val proxySelector: ProxySelector get() = throw UnsupportedOperationException()
    override val proxyAuthenticator: Authenticator get() = throw UnsupportedOperationException()
    override val sslSocketFactoryOrNull: SSLSocketFactory? get() = throw UnsupportedOperationException()
    override val x509TrustManagerOrNull: X509TrustManager? get() = throw UnsupportedOperationException()
    override val hostnameVerifier: HostnameVerifier get() = throw UnsupportedOperationException()
    override val certificatePinner: CertificatePinner get() = throw UnsupportedOperationException()
    override val connectionPool: ConnectionPool get() = throw UnsupportedOperationException()
    override val eventListener: EventListener get() = throw UnsupportedOperationException()
    override fun withDns(dns: Dns): Interceptor.Chain = throw UnsupportedOperationException()
    override fun withSocketFactory(socketFactory: SocketFactory): Interceptor.Chain = throw UnsupportedOperationException()
    override fun withRetryOnConnectionFailure(retryOnConnectionFailure: Boolean): Interceptor.Chain = throw UnsupportedOperationException()
    override fun withAuthenticator(authenticator: Authenticator): Interceptor.Chain = throw UnsupportedOperationException()
    override fun withCookieJar(cookieJar: CookieJar): Interceptor.Chain = throw UnsupportedOperationException()
    override fun withCache(cache: Cache?): Interceptor.Chain = throw UnsupportedOperationException()
    override fun withProxy(proxy: Proxy?): Interceptor.Chain = throw UnsupportedOperationException()
    override fun withProxySelector(proxySelector: ProxySelector): Interceptor.Chain = throw UnsupportedOperationException()
    override fun withProxyAuthenticator(proxyAuthenticator: Authenticator): Interceptor.Chain = throw UnsupportedOperationException()
    override fun withHostnameVerifier(hostnameVerifier: HostnameVerifier): Interceptor.Chain = throw UnsupportedOperationException()
    override fun withCertificatePinner(certificatePinner: CertificatePinner): Interceptor.Chain = throw UnsupportedOperationException()
    override fun withConnectionPool(connectionPool: ConnectionPool): Interceptor.Chain = throw UnsupportedOperationException()
    override fun withSslSocketFactory(
        sslSocketFactory: SSLSocketFactory?,
        x509TrustManager: X509TrustManager?,
    ): Interceptor.Chain = throw UnsupportedOperationException()
}
