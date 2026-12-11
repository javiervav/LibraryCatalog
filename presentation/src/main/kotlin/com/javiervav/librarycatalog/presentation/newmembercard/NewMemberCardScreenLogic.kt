package com.javiervav.librarycatalog.presentation.newmembercard

/**
 * The default name ("Tarjeta N") to put in the name field, or null if nothing must be written.
 * It is written at most once: when the names of the saved cards are known ([existingNames] not
 * null), it has not been written yet ([alreadyApplied]) and the field is still empty, so that
 * nothing the person typed is overwritten. Pure.
 */
internal fun defaultNameToApply(
    existingNames: List<String>?,
    alreadyApplied: Boolean,
    currentText: CharSequence,
    format: (Int) -> String,
): String? {
    if (alreadyApplied || existingNames == null || currentText.isNotEmpty()) return null
    return format(firstFreeCardNumber(existingNames, format))
}

/** True when `onSaved()` must be called now: the card is saved and it has not been reported yet. Pure. */
internal fun shouldNotifySaved(isSaved: Boolean, alreadyNotified: Boolean): Boolean = isSaved && !alreadyNotified
