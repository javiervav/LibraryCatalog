package com.javiervav.librarycatalog.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Navigation keys of the app, one per destination (ADR-015). */
@Serializable
sealed interface AppNavKey : NavKey

/** Start destination: search and results. */
@Serializable
data object Search : AppNavKey

/**
 * Book detail. [bookId] is `BookId.value` as a String (ADR-015, ADR-022). [visitId] makes each
 * opening a separate entry (ADR-067); its default only serves a stack saved by an earlier version.
 */
@Serializable
data class Detail(val bookId: String, val visitId: String = "") : AppNavKey

/** Books of an author. [authorName] is ready to show. [visitId] makes each opening a separate entry (ADR-067). */
@Serializable
data class AuthorBooks(val authorId: String, val authorName: String, val visitId: String) : AppNavKey

/** Root of the Explore tab (ADR-073). */
@Serializable
data object Explore : AppNavKey

/**
 * Comics of a theme. [themeId] is the name of a ComicThemeUIModel. [visitId] makes each opening a
 * separate entry (ADR-067).
 */
@Serializable
data class ThemeBooks(val themeId: String, val visitId: String) : AppNavKey

/**
 * Books for children of a theme. [themeId] is the name of a ChildrenThemeUIModel. [visitId] makes
 * each opening a separate entry (ADR-067).
 */
@Serializable
data class ChildrenThemeBooks(val themeId: String, val visitId: String) : AppNavKey

/**
 * Comics of a theme from 6 to 13. [themeId] is the name of a ComicThemeUIModel, never EROTIC
 * (ADR-082). [visitId] makes each opening a separate entry (ADR-067).
 */
@Serializable
data class ChildrenComicBooks(val themeId: String, val visitId: String) : AppNavKey

/** Root of the Favorites tab (ADR-036). */
@Serializable
data object Favorites : AppNavKey

/** Root of the comic news tab (ADR-063). */
@Serializable
data object ComicNews : AppNavKey

/** Root of the member card tab (ADR-044). */
@Serializable
data object MemberCards : AppNavKey

/** "Nueva tarjeta". [sourceUri] is the content URI chosen in the system picker, as text (ADR-042). */
@Serializable
data class NewMemberCard(val sourceUri: String) : AppNavKey

/** Full-screen card image (design, section 5; optional step M14). [imagePath] is the stored image path. */
@Serializable
data class MemberCardImage(val imagePath: String) : AppNavKey
