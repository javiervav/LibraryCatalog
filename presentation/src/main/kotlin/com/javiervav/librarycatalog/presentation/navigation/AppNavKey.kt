package com.javiervav.librarycatalog.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Navigation keys of the app, one per destination (ADR-015). */
@Serializable
sealed interface AppNavKey : NavKey

/** Start destination: search and results. */
@Serializable
data object Search : AppNavKey

/** Book detail. [bookId] is `BookId.value` as a String (ADR-015, ADR-022). */
@Serializable
data class Detail(val bookId: String) : AppNavKey

/** Root of the Favorites tab (ADR-036). */
@Serializable
data object Favorites : AppNavKey
