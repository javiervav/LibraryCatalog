package com.javiervav.librarycatalog.data.di

import android.content.Context
import coil3.ImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.javiervav.librarycatalog.data.cover.CoverImageKeyMapper
import com.javiervav.librarycatalog.data.cover.CoverResponseInterceptor
import com.javiervav.librarycatalog.data.cover.FailedCoverUrls
import com.javiervav.librarycatalog.data.cover.LocalCoverCacheInterceptor
import com.javiervav.librarycatalog.data.network.UserAgentInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import javax.inject.Singleton
import okhttp3.Cache
import okhttp3.CookieJar
import okhttp3.Dispatcher
import okhttp3.OkHttpClient

private const val COVER_CACHE_DIRECTORY = "covers"
private const val COVER_CACHE_BYTES = 20L * 1024 * 1024
private const val MAX_REQUESTS_PER_HOST = 4

@Module
@InstallIn(SingletonComponent::class)
internal object CoverImageModule {

    /**
     * The only image loader of the app (ADR-047, ADR-048). The image `OkHttpClient` is built here
     * and is not a Hilt binding, so it does not clash with the OPAC client. Timeouts are the OkHttp
     * defaults on purpose (ADR-048, point 1): no `*Timeout` is called. The disk cache is OkHttp's
     * (it honours Cache-Control); Coil's own disk cache is off so images are not stored twice.
     */
    @Provides
    @Singleton
    fun provideCoverImageLoader(
        @ApplicationContext context: Context,
        appInfo: AppInfo,
        failed: FailedCoverUrls,
    ): ImageLoader {
        val dispatcher = Dispatcher().apply { maxRequestsPerHost = MAX_REQUESTS_PER_HOST }
        val client = OkHttpClient.Builder()
            .cookieJar(CookieJar.NO_COOKIES)
            .followRedirects(false)
            .dispatcher(dispatcher)
            .cache(Cache(File(context.cacheDir, COVER_CACHE_DIRECTORY), COVER_CACHE_BYTES))
            .addInterceptor(
                UserAgentInterceptor(UserAgentInterceptor.format(appInfo.versionName, appInfo.androidVersion)),
            )
            .addInterceptor(CoverResponseInterceptor(failed))
            // Network interceptor so the HTTP cache stores the rewritten headers (ADR-051, point 7).
            .addNetworkInterceptor(LocalCoverCacheInterceptor())
            .build()
        return ImageLoader.Builder(context)
            .diskCache(null)
            .components {
                add(OkHttpNetworkFetcherFactory(callFactory = { client }))
                add(CoverImageKeyMapper())
            }
            .build()
    }
}
