package com.javiervav.librarycatalog.presentation.membercards

import com.javiervav.librarycatalog.domain.model.MemberCardRules

/**
 * True if [text] is a name the domain accepts: not blank and, once trimmed, at most
 * [MemberCardRules.MAX_NAME_LENGTH] UTF-16 units (the same criterion as the domain). Pure.
 */
internal fun isValidCardName(text: CharSequence): Boolean = MemberCardRules.normalizeName(text.toString()) != null
