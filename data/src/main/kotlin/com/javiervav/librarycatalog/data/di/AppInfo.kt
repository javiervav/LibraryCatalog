package com.javiervav.librarycatalog.data.di

/**
 * Platform data for the User-Agent (ADR-007). `:data` cannot read it (no `android.*`, ADR-010),
 * so `:app` creates it and the `OkHttpClient` provider consumes it.
 */
data class AppInfo(
    /** versionName of the installed app, e.g. "1.0". */
    val versionName: String,
    /** Android release, e.g. "16" (Build.VERSION.RELEASE). */
    val androidVersion: String,
)
