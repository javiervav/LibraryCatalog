package com.javiervav.librarycatalog.data.di

import com.javiervav.librarycatalog.data.network.LanguageInterceptor
import com.javiervav.librarycatalog.data.network.UserAgentInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import okhttp3.CookieJar
import okhttp3.OkHttpClient

@Module
@InstallIn(SingletonComponent::class)
internal object DataModule {

    @Provides
    @DefaultDispatcher
    fun provideDefaultDispatcher(): CoroutineDispatcher = Dispatchers.Default

    /**
     * The single HTTP client of the app (ADR-007, ADR-023): language and User-Agent
     * interceptors, no cookies, no cache, no redirects (ADR-030) and no timeouts of its own (OkHttp defaults).
     * The app and Android versions arrive in [AppInfo], supplied by `:app` (`:data` must not use
     * `android.*`, ADR-010).
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(appInfo: AppInfo): OkHttpClient =
        OkHttpClient.Builder()
            .cookieJar(CookieJar.NO_COOKIES)
            .cache(null)
            .followRedirects(false)
            .addInterceptor(LanguageInterceptor)
            .addInterceptor(UserAgentInterceptor(UserAgentInterceptor.format(appInfo.versionName, appInfo.androidVersion)))
            .build()
}
