package com.javiervav.librarycatalog.presentation.detail

private val TRAILING_PARENTHESIS = Regex("""\([^()]*\)$""")

/**
 * Turns a catalog heading into a name to show: "Loeb, Jeph (1958- )" is "Jeph Loeb". The final
 * parenthesis is removed and, with exactly one comma and text on both sides, the two parts are
 * swapped. Anything else is kept as it is; if nothing is left, [name] is returned.
 */
internal fun authorDisplayName(name: String): String {
    val heading = name.trim().replace(TRAILING_PARENTHESIS, "").trim()
    if (heading.isEmpty()) return name
    val parts = heading.split(',').map { it.trim() }
    return if (parts.size == 2 && parts.none { it.isEmpty() }) "${parts[1]} ${parts[0]}" else heading
}
