package com.javiervav.librarycatalog.presentation.newmembercard

import com.javiervav.librarycatalog.domain.model.MemberCardRules

/** Smallest n >= 1 such that format(n) is not in [existingNames] (exact match). Pure. */
internal fun firstFreeCardNumber(existingNames: Collection<String>, format: (Int) -> String): Int {
    val taken = existingNames.toSet()
    var n = 1
    while (format(n) in taken) n++
    return n
}

/**
 * Whether "Guardar" is enabled for the text of the field: a prepared image, not saving or saved, and a
 * name that is valid after normalizing (1..MAX_NAME_LENGTH characters once trimmed). Pure.
 */
internal fun NewMemberCardUIState.canSave(name: String): Boolean =
    image is NewMemberCardImageUIModel.Ready &&
        !isSaving &&
        !isSaved &&
        MemberCardRules.normalizeName(name) != null
