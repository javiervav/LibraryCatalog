package com.javiervav.librarycatalog.presentation.favorites

/** Where the accessibility focus goes when the move mode starts or ends (ui-models.md, 5c.11). */
internal sealed interface FocusTarget {
    /** The card with this id. */
    data class Card(val id: String) : FocusTarget
}
