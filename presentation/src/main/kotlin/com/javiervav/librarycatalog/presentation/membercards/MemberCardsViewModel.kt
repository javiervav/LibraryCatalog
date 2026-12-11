package com.javiervav.librarycatalog.presentation.membercards

import androidx.lifecycle.viewModelScope
import com.javiervav.librarycatalog.domain.model.MemberCardId
import com.javiervav.librarycatalog.domain.usecase.DeleteMemberCardUseCase
import com.javiervav.librarycatalog.domain.usecase.GetLastShownMemberCardUseCase
import com.javiervav.librarycatalog.domain.usecase.ObserveMemberCardsUseCase
import com.javiervav.librarycatalog.domain.usecase.RenameMemberCardUseCase
import com.javiervav.librarycatalog.domain.usecase.ReplaceMemberCardImageUseCase
import com.javiervav.librarycatalog.domain.usecase.SetLastShownMemberCardUseCase
import com.javiervav.librarycatalog.presentation.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * State holder of the member card screen (ADR-041, ui-models 5d.6). The database is the
 * single source of truth: add, delete, rename and replace never change the state by
 * themselves; the state changes when the observed list emits.
 *
 * Repository writes (delete, replace, rename) also clean up files that no card references,
 * including pending prepared images (ADR-041). So no repository operation may run while
 * another screen holds a prepared image that has not been saved yet (for example "Nueva
 * tarjeta"); the navigation keeps both screens from acting at the same time.
 */
@HiltViewModel
class MemberCardsViewModel @Inject constructor(
    observeMemberCards: ObserveMemberCardsUseCase,
    getLastShownMemberCard: GetLastShownMemberCardUseCase,
    private val setLastShownMemberCard: SetLastShownMemberCardUseCase,
    private val renameMemberCard: RenameMemberCardUseCase,
    private val replaceMemberCardImage: ReplaceMemberCardImageUseCase,
    private val deleteMemberCard: DeleteMemberCardUseCase,
) : MviViewModel<MemberCardsUIState, MemberCardsUIEvent, MemberCardsMutation>(
    MemberCardsUIState.Loading,
    ::reduce,
) {

    init {
        viewModelScope.launch {
            // Read once: the last shown card is not observed (ADR-041). It is only used on
            // the first load; later emissions carry it but the reducer ignores it.
            val lastShown = getLastShownMemberCard()
            observeMemberCards().collect { mutate(MemberCardsMutation.CardsLoaded(it, lastShown)) }
        }
    }

    override fun onEvent(event: MemberCardsUIEvent) {
        when (event) {
            is MemberCardsUIEvent.CardShown -> cardShown(event.cardId)
            MemberCardsUIEvent.AddBlocked -> ifContent { mutate(MemberCardsMutation.LimitDialogShown) }
            is MemberCardsUIEvent.DeleteClicked ->
                ifContent { mutate(MemberCardsMutation.DeleteDialogShown(event.cardId)) }
            is MemberCardsUIEvent.RenameClicked ->
                ifContent { mutate(MemberCardsMutation.RenameDialogShown(event.cardId)) }
            is MemberCardsUIEvent.DeleteConfirmed -> deleteConfirmed(event.cardId)
            is MemberCardsUIEvent.RenameConfirmed -> renameConfirmed(event.cardId, event.name)
            is MemberCardsUIEvent.ReplaceImage -> replaceImage(event.cardId, event.sourceUri)
            MemberCardsUIEvent.DialogDismissed -> ifContent { mutate(MemberCardsMutation.DialogDismissed) }
        }
    }

    private inline fun ifContent(action: (MemberCardsUIState.Content) -> Unit) {
        (state.value as? MemberCardsUIState.Content)?.let(action)
    }

    private fun cardShown(id: String) {
        val content = state.value as? MemberCardsUIState.Content ?: return
        if (content.cards.none { it.id == id }) return
        mutate(MemberCardsMutation.CardShown(id))
        // Written every time, even if it was already the current card: a delete changes the
        // visible card without a swipe. No loop: only the pager sends CardShown, once settled.
        viewModelScope.launch { withContext(NonCancellable) { setLastShownMemberCard(MemberCardId(id)) } }
    }

    private fun deleteConfirmed(id: String) {
        val content = state.value as? MemberCardsUIState.Content ?: return
        if ((content.dialog as? MemberCardsDialogUIModel.ConfirmDelete)?.cardId != id) return
        mutate(MemberCardsMutation.DialogDismissed)
        // The card disappears when the observed list emits.
        viewModelScope.launch { withContext(NonCancellable) { deleteMemberCard(MemberCardId(id)) } }
    }

    private fun renameConfirmed(id: String, name: String) {
        val content = state.value as? MemberCardsUIState.Content ?: return
        if ((content.dialog as? MemberCardsDialogUIModel.Rename)?.cardId != id) return
        mutate(MemberCardsMutation.DialogDismissed)
        viewModelScope.launch {
            // InvalidName and NotFound are ignored: the UI disables "Guardar" for a blank
            // name, and the card is already gone. The name changes when the list emits.
            withContext(NonCancellable) { renameMemberCard(MemberCardId(id), name) }
        }
    }

    private fun replaceImage(id: String, sourceUri: String) {
        val content = state.value as? MemberCardsUIState.Content ?: return
        if (content.replacingCardId != null || content.cards.none { it.id == id }) return
        mutate(MemberCardsMutation.ReplaceStarted(id))
        viewModelScope.launch {
            withContext(NonCancellable) {
                // Any failure (unreadable image, no space, card gone) leaves the card as it
                // was, in state 5, with no new text (design). The outcome is not used.
                replaceMemberCardImage(MemberCardId(id), sourceUri)
                mutate(MemberCardsMutation.ReplaceFinished(id))
            }
        }
    }
}
