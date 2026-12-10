package com.javiervav.librarycatalog.presentation.favorites

/** Where the accessibility focus goes after a favorite is removed (design, section 4). */
internal sealed interface FocusTarget {
    /** The card with this id (the next one, or the previous one if the last was removed). */
    data class Card(val id: String) : FocusTarget

    /** The title of the screen, when no card is left. */
    data object Title : FocusTarget
}

/** A removal requested by the user and not yet reflected in the list. */
internal data class PendingRemoval(val removedId: String, val idsBefore: List<String>)

/**
 * Pure rule for the focus after a removal. Returns null while [PendingRemoval.removedId] is still
 * in [currentIds] (the database has not emitted yet). Otherwise: the card that followed the
 * removed one; if none, the one that preceded it; if the list is empty, the title.
 */
internal fun focusTargetAfterRemoval(pending: PendingRemoval, currentIds: List<String>): FocusTarget? {
    if (pending.removedId in currentIds) return null
    if (currentIds.isEmpty()) return FocusTarget.Title
    val index = pending.idsBefore.indexOf(pending.removedId)
    val before = if (index >= 0) pending.idsBefore.take(index) else emptyList()
    val after = if (index >= 0) pending.idsBefore.drop(index + 1) else emptyList()
    val id = after.firstOrNull { it in currentIds }
        ?: before.lastOrNull { it in currentIds }
        ?: currentIds.first()
    return FocusTarget.Card(id)
}
