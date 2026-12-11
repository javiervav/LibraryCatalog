package com.javiervav.librarycatalog.presentation.membercards

sealed interface MemberCardsUIEvent {
    /** The pager settled on a card (swipe, or after the state changed the card). */
    data class CardShown(val cardId: String) : MemberCardsUIEvent

    /** "+" with canAdd == false. */
    data object AddBlocked : MemberCardsUIEvent

    data class DeleteClicked(val cardId: String) : MemberCardsUIEvent

    data class DeleteConfirmed(val cardId: String) : MemberCardsUIEvent

    data class RenameClicked(val cardId: String) : MemberCardsUIEvent

    data class RenameConfirmed(val cardId: String, val name: String) : MemberCardsUIEvent

    /** State 5, "Elegir otra imagen", after the picker returns a URI (ADR-042). */
    data class ReplaceImage(val cardId: String, val sourceUri: String) : MemberCardsUIEvent

    /** "Entendido", "Cancelar", tap outside or back on any dialog. */
    data object DialogDismissed : MemberCardsUIEvent
}
