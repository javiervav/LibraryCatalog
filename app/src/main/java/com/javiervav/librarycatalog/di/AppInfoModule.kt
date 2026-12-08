package com.javiervav.librarycatalog.di

import android.content.Context
import android.os.Build
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Named

/**
 * Supplies app and platform version strings that `:data` needs for the User-Agent but cannot
 * read itself (it must not use `android.*`, ADR-010). It contains no network configuration.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppInfoModule {

    @Provides
    @Named("appVersionName")
    fun provideAppVersionName(@ApplicationContext context: Context): String =
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()

    @Provides
    @Named("androidVersion")
    fun provideAndroidVersion(): String = Build.VERSION.RELEASE
}
