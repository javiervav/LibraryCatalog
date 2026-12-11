package com.javiervav.librarycatalog.presentation.membercards

import com.javiervav.librarycatalog.domain.model.MemberCardId
import com.javiervav.librarycatalog.domain.model.MemberCardModel

sealed interface MemberCardsMutation {
    /** [lastShownId] is only used on the first load (from Loading). */
    data class CardsLoaded(
        val cards: List<MemberCardModel>,
        val lastShownId: MemberCardId?,
    ) : MemberCardsMutation

    data class CardShown(val cardId: String) : MemberCardsMutation

    data object LimitDialogShown : MemberCardsMutation

    data class DeleteDialogShown(val cardId: String) : MemberCardsMutation

    data class RenameDialogShown(val cardId: String) : MemberCardsMutation

    data object DialogDismissed : MemberCardsMutation

    data class ReplaceStarted(val cardId: String) : MemberCardsMutation

    data class ReplaceFinished(val cardId: String) : MemberCardsMutation
}
