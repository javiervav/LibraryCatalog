package com.javiervav.librarycatalog.domain.model

object MemberCardRules {
    const val MAX_CARDS = 5
    const val MAX_NAME_LENGTH = 24

    /** The name to save: [name] trimmed, or null if it is blank or longer than MAX_NAME_LENGTH. Pure. */
    fun normalizeName(name: String): String? {
        val trimmed = name.trim()
        return trimmed.takeIf { it.isNotEmpty() && it.length <= MAX_NAME_LENGTH }
    }
}
