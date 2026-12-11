package com.javiervav.librarycatalog.presentation.newmembercard

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.MemberCardError
import com.javiervav.librarycatalog.domain.model.MemberCardId
import com.javiervav.librarycatalog.domain.model.MemberCardModel
import com.javiervav.librarycatalog.domain.model.PreparedImageModel

sealed interface NewMemberCardMutation {
    data class CardsLoaded(val cards: List<MemberCardModel>) : NewMemberCardMutation

    data object ImagePreparing : NewMemberCardMutation

    data class ImagePrepared(
        val result: Outcome<PreparedImageModel, MemberCardError>,
    ) : NewMemberCardMutation

    data object SaveStarted : NewMemberCardMutation

    data class SaveFinished(val result: Outcome<MemberCardId, MemberCardError>) : NewMemberCardMutation

    data object NoSpaceDialogDismissed : NewMemberCardMutation
}
