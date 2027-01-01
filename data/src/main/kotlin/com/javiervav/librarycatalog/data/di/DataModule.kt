package com.javiervav.librarycatalog.data.di

import android.content.ContentResolver
import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.javiervav.librarycatalog.data.datasource.local.ComicNewsDao
import com.javiervav.librarycatalog.data.datasource.local.ComicNewsDatabase
import com.javiervav.librarycatalog.data.datasource.local.FavoritesDao
import com.javiervav.librarycatalog.data.datasource.local.FavoritesDatabase
import com.javiervav.librarycatalog.data.datasource.local.MemberCardDirectories
import com.javiervav.librarycatalog.data.datasource.local.MemberCardsDao
import com.javiervav.librarycatalog.data.datasource.local.MemberCardsDatabase
import com.javiervav.librarycatalog.data.network.LanguageInterceptor
import com.javiervav.librarycatalog.data.network.UserAgentInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import java.time.Clock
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

    @Provides
    @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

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

    /** The favorites database (ADR-034): system SQLite through [AndroidSQLiteDriver]; no destructive migrations. */
    @Provides
    @Singleton
    fun provideFavoritesDatabase(@ApplicationContext context: Context): FavoritesDatabase =
        Room.databaseBuilder<FavoritesDatabase>(context, "favorites.db")
            .setDriver(AndroidSQLiteDriver())
            .build()

    @Provides
    fun provideFavoritesDao(database: FavoritesDatabase): FavoritesDao = database.favoritesDao()

    /** The member cards database (ADR-041): its own file, same driver and rules as the favorites one. */
    @Provides
    @Singleton
    fun provideMemberCardsDatabase(@ApplicationContext context: Context): MemberCardsDatabase =
        Room.databaseBuilder<MemberCardsDatabase>(context, "member_cards.db")
            .setDriver(AndroidSQLiteDriver())
            .build()

    @Provides
    fun provideMemberCardsDao(database: MemberCardsDatabase): MemberCardsDao = database.memberCardsDao()

    /** The comic news database (ADR-062): its own file, same driver and rules as the favorites one. */
    @Provides
    @Singleton
    fun provideComicNewsDatabase(@ApplicationContext context: Context): ComicNewsDatabase =
        Room.databaseBuilder<ComicNewsDatabase>(context, "comic_news.db")
            .setDriver(AndroidSQLiteDriver())
            .build()

    @Provides
    fun provideComicNewsDao(database: ComicNewsDatabase): ComicNewsDao = database.comicNewsDao()

    /** Gives the day of the daily comic news check (ADR-061) and the year of an open year range. */
    @Provides
    fun provideClock(): Clock = Clock.systemDefaultZone()

    /** Both directories live in `noBackupFilesDir`, so they are never backed up (ADR-041). */
    @Provides
    @Singleton
    fun provideMemberCardDirectories(@ApplicationContext context: Context): MemberCardDirectories =
        MemberCardDirectories(
            cards = File(context.noBackupFilesDir, "member_cards"),
            pending = File(context.noBackupFilesDir, "member_card_pending"),
        )

    /** For [com.javiervav.librarycatalog.data.datasource.local.AndroidMemberCardImagePreparer] (ADR-043). */
    @Provides
    fun provideContentResolver(@ApplicationContext context: Context): ContentResolver = context.contentResolver
}
