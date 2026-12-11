package com.javiervav.librarycatalog.presentation.newmembercard

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.MemberCardError

internal fun reduce(state: NewMemberCardUIState, mutation: NewMemberCardMutation): NewMemberCardUIState =
    when (mutation) {
        is NewMemberCardMutation.CardsLoaded -> state.copy(existingNames = mutation.cards.map { it.name })
        NewMemberCardMutation.ImagePreparing -> state.copy(image = NewMemberCardImageUIModel.Preparing)
        is NewMemberCardMutation.ImagePrepared -> when (val result = mutation.result) {
            is Outcome.Success -> state.copy(image = NewMemberCardImageUIModel.Ready(result.value.path))
            is Outcome.Failure -> when (result.error) {
                // Same dialog as on save; the step 6 panel stays below to pick another image.
                MemberCardError.StorageFailed ->
                    state.copy(image = NewMemberCardImageUIModel.Unreadable, showNoSpaceDialog = true)
                // Only ImageUnreadable is possible; the rest are for exhaustiveness.
                MemberCardError.ImageUnreadable,
                MemberCardError.LimitReached,
                MemberCardError.InvalidName,
                MemberCardError.NotFound,
                -> state.copy(image = NewMemberCardImageUIModel.Unreadable)
            }
        }
        NewMemberCardMutation.SaveStarted -> state.copy(isSaving = true)
        is NewMemberCardMutation.SaveFinished -> when (val result = mutation.result) {
            is Outcome.Success -> state.copy(isSaving = false, isSaved = true)
            is Outcome.Failure -> when (result.error) {
                MemberCardError.LimitReached -> state.copy(isSaving = false, showLimitDialog = true)
                MemberCardError.StorageFailed -> state.copy(isSaving = false, showNoSpaceDialog = true)
                // The prepared copy is gone.
                MemberCardError.ImageUnreadable ->
                    state.copy(isSaving = false, image = NewMemberCardImageUIModel.Unreadable)
                // Should not arrive: the UI disables "Guardar".
                MemberCardError.InvalidName,
                MemberCardError.NotFound,
                -> state.copy(isSaving = false)
            }
        }
        NewMemberCardMutation.NoSpaceDialogDismissed -> state.copy(showNoSpaceDialog = false)
    }
