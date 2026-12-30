package com.javiervav.librarycatalog.di

import android.content.Context
import android.os.Build
import com.javiervav.librarycatalog.data.di.AppInfo
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

/**
 * Supplies [AppInfo], the platform data `:data` needs for the User-Agent but cannot read itself
 * (it must not use `android.*`, ADR-010). It contains no network configuration.
 */
@Module
@InstallIn(SingletonComponent::class)
internal object AppInfoModule {

    @Provides
    fun provideAppInfo(@ApplicationContext context: Context): AppInfo =
        AppInfo(
            versionName = context.packageManager
                .getPackageInfo(context.packageName, 0)
                .versionName
                .orEmpty(),
            androidVersion = Build.VERSION.RELEASE,
        )
}
