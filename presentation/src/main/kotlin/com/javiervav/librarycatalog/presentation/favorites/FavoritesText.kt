package com.javiervav.librarycatalog.presentation.favorites

/**
 * Joins the spoken parts of a card into one sentence list: "Title. Signatura X. Sala Y. State."
 * Blank parts are skipped. The visible punctuation (colons) is never part of the parts.
 */
internal fun spokenDescription(parts: List<String>): String =
    parts.filter { it.isNotBlank() }.joinToString(separator = ". ", postfix = ".")
