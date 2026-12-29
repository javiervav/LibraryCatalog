package com.javiervav.librarycatalog.presentation.common

/** A "/" with whitespace before it and whitespace or the end after it (ISBD punctuation, ADR-057). */
private val ResponsibilitySlash = Regex("""\s/(?:\s|$)""")

/**
 * Text before the first "/" that has whitespace before it and whitespace or the end after it.
 * If there is no such slash, or nothing precedes it, returns [title] unchanged.
 */
internal fun shortTitleOf(title: String): String {
    val slash = ResponsibilitySlash.find(title) ?: return title
    return title.substring(0, slash.range.first).trim().ifEmpty { title }
}
