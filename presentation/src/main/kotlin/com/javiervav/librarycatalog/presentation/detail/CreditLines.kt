package com.javiervav.librarycatalog.presentation.detail

import com.javiervav.librarycatalog.presentation.common.responsibilityOf

/** A closing period after a whole word; initials and "Jr." keep theirs. */
private val ClosingPeriod = Regex("""(?<=\p{L}{4})\.$""")

/** One "Role: name" line per ";" part of the statement of responsibility, when it can be told. */
internal fun creditLinesOf(title: String): List<String> =
    responsibilityOf(title).orEmpty().split(';')
        .map { it.trim().replace(ClosingPeriod, "") }
        .filter { it.isNotEmpty() }
        .map { part -> creditLineOf(part).replaceFirstChar { it.uppercase() } }

/**
 * The catalogue writes "role, name" or "name, role"; a role is told apart by its lowercase
 * initial, or by being a single word before the comma. Anything else (a list of names) stays.
 */
private fun creditLineOf(part: String): String {
    if (',' !in part) return part
    val first = part.substringBefore(',').trim()
    val rest = part.substringAfter(',').trim()
    val last = part.substringAfterLast(',').trim()
    return when {
        first.firstOrNull()?.isLowerCase() == true -> "$first: $rest"
        last.firstOrNull()?.isLowerCase() == true ->
            "${last.replaceFirstChar { it.uppercase() }}: ${part.substringBeforeLast(',').trim()}"
        ' ' !in first -> "$first: $rest"
        else -> part
    }
}
