package com.javiervav.librarycatalog.presentation.membercards

import com.javiervav.librarycatalog.domain.model.MemberCardRules

internal fun reduce(state: MemberCardsUIState, mutation: MemberCardsMutation): MemberCardsUIState =
    when (mutation) {
        is MemberCardsMutation.CardsLoaded -> state.withCards(mutation)
        is MemberCardsMutation.CardShown -> state.ifContent {
            if (cards.any { it.id == mutation.cardId }) copy(currentCardId = mutation.cardId) else this
        }
        MemberCardsMutation.LimitDialogShown -> state.ifContent {
            if (canAdd) this else copy(dialog = MemberCardsDialogUIModel.LimitReached)
        }
        is MemberCardsMutation.DeleteDialogShown -> state.ifContent {
            cards.firstOrNull { it.id == mutation.cardId }
                ?.let { copy(dialog = MemberCardsDialogUIModel.ConfirmDelete(it.id, it.name)) }
                ?: this
        }
        is MemberCardsMutation.RenameDialogShown -> state.ifContent {
            cards.firstOrNull { it.id == mutation.cardId }
                ?.let { copy(dialog = MemberCardsDialogUIModel.Rename(it.id, it.name)) }
                ?: this
        }
        MemberCardsMutation.DialogDismissed -> state.ifContent { copy(dialog = null) }
        is MemberCardsMutation.ReplaceStarted -> state.ifContent {
            if (cards.any { it.id == mutation.cardId }) copy(replacingCardId = mutation.cardId) else this
        }
        is MemberCardsMutation.ReplaceFinished -> state.ifContent {
            if (replacingCardId == mutation.cardId) copy(replacingCardId = null) else this
        }
    }

private inline fun MemberCardsUIState.ifContent(
    transform: MemberCardsUIState.Content.() -> MemberCardsUIState,
): MemberCardsUIState = if (this is MemberCardsUIState.Content) transform() else this

private fun MemberCardsUIState.withCards(mutation: MemberCardsMutation.CardsLoaded): MemberCardsUIState {
    val cards = mutation.cards.map { it.toUIModel() }
    if (cards.isEmpty()) return MemberCardsUIState.Empty
    val canAdd = cards.size < MemberCardRules.MAX_CARDS
    return when (this) {
        MemberCardsUIState.Loading -> {
            val lastShown = mutation.lastShownId?.value
            MemberCardsUIState.Content(
                cards = cards,
                currentCardId = lastShown?.takeIf { id -> cards.any { it.id == id } } ?: cards.first().id,
                canAdd = canAdd,
            )
        }
        MemberCardsUIState.Empty -> MemberCardsUIState.Content(
            cards = cards,
            currentCardId = cards.last().id,
            canAdd = canAdd,
        )
        is MemberCardsUIState.Content -> {
            val oldIds = this.cards.map { it.id }.toSet()
            val newIds = cards.map { it.id }
            val lastNew = newIds.lastOrNull { it !in oldIds }
            val current = when {
                lastNew != null -> lastNew
                currentCardId in newIds -> currentCardId
                // The current card is gone: the one now at its index (right), else the last (left).
                else -> cards.getOrNull(this.cards.indexOfFirst { it.id == currentCardId }.coerceAtLeast(0))
                    ?.id ?: cards.last().id
            }
            val dialogStillValid = when (val d = dialog) {
                null -> true
                MemberCardsDialogUIModel.LimitReached -> !canAdd
                is MemberCardsDialogUIModel.ConfirmDelete -> d.cardId in newIds
                is MemberCardsDialogUIModel.Rename -> d.cardId in newIds
            }
            copy(
                cards = cards,
                currentCardId = current,
                canAdd = canAdd,
                replacingCardId = replacingCardId?.takeIf { it in newIds },
                dialog = dialog.takeIf { dialogStillValid },
            )
        }
    }
}
