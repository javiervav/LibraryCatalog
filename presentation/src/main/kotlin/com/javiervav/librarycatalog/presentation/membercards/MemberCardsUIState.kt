package com.javiervav.librarycatalog.presentation.membercards

data class MemberCardUIModel(
    /** MemberCardId.value. */
    val id: String,
    val name: String,
    /** Private file of the app (ADR-041); decoded in the UI (ADR-043). */
    val imagePath: String,
)

sealed interface MemberCardsDialogUIModel {
    /** State 7: "Máximo de tarjetas". */
    data object LimitReached : MemberCardsDialogUIModel

    /** State 8: "¿Borrar «{name}»?". */
    data class ConfirmDelete(val cardId: String, val name: String) : MemberCardsDialogUIModel

    /** "Cambiar nombre"; the field starts with [name]. */
    data class Rename(val cardId: String, val name: String) : MemberCardsDialogUIModel
}

sealed interface MemberCardsUIState {
    /** State 1: skeleton. */
    data object Loading : MemberCardsUIState

    /** State 2: "Añade tu tarjeta de socio". */
    data object Empty : MemberCardsUIState

    data class Content(
        /** Order of addition, oldest first (left). 1..MemberCardRules.MAX_CARDS. */
        val cards: List<MemberCardUIModel>,
        /** The card to show. Always one of [cards]. */
        val currentCardId: String,
        /** False with MAX_CARDS cards: "+" opens the limit dialog instead of the picker. */
        val canAdd: Boolean,
        /** Card whose image is being replaced: its image slot shows the skeleton (state 6). */
        val replacingCardId: String? = null,
        val dialog: MemberCardsDialogUIModel? = null,
    ) : MemberCardsUIState
}
