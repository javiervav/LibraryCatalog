package com.javiervav.librarycatalog.presentation.newmembercard

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.MemberCardError
import com.javiervav.librarycatalog.domain.model.MemberCardId
import com.javiervav.librarycatalog.domain.model.PreparedImageModel
import com.javiervav.librarycatalog.domain.model.aMemberCardModel
import kotlin.test.Test
import kotlin.test.assertEquals

class NewMemberCardReducerTest {
    private val initial = NewMemberCardUIState()
    private val ready = NewMemberCardUIState(image = NewMemberCardImageUIModel.Ready("/p"), existingNames = listOf("A"))

    private fun prepared(error: MemberCardError) = NewMemberCardMutation.ImagePrepared(Outcome.Failure(error))

    private fun finished(error: MemberCardError) = NewMemberCardMutation.SaveFinished(Outcome.Failure(error))

    @Test
    fun `initial state is preparing with no names`() {
        assertEquals(NewMemberCardImageUIModel.Preparing, initial.image)
        assertEquals(null, initial.existingNames)
        assertEquals(NewMemberCardUIState(), initial)
    }

    @Test
    fun `CardsLoaded sets the names in order`() {
        val cards = listOf(aMemberCardModel(id = MemberCardId("1"), name = "B"), aMemberCardModel(id = MemberCardId("2"), name = "A"))
        assertEquals(listOf("B", "A"), reduce(initial, NewMemberCardMutation.CardsLoaded(cards)).existingNames)
        assertEquals(emptyList(), reduce(initial, NewMemberCardMutation.CardsLoaded(emptyList())).existingNames)
    }

    @Test
    fun `ImagePreparing sets Preparing`() {
        assertEquals(
            ready.copy(image = NewMemberCardImageUIModel.Preparing),
            reduce(ready, NewMemberCardMutation.ImagePreparing),
        )
    }

    @Test
    fun `ImagePrepared success sets Ready with the path`() {
        assertEquals(
            initial.copy(image = NewMemberCardImageUIModel.Ready("/x")),
            reduce(initial, NewMemberCardMutation.ImagePrepared(Outcome.Success(PreparedImageModel("/x")))),
        )
    }

    @Test
    fun `ImagePrepared StorageFailed sets Unreadable and shows the no space dialog`() {
        assertEquals(
            initial.copy(image = NewMemberCardImageUIModel.Unreadable, showNoSpaceDialog = true),
            reduce(initial, prepared(MemberCardError.StorageFailed)),
        )
    }

    @Test
    fun `ImagePrepared other failures set Unreadable without dialog`() {
        listOf(
            MemberCardError.ImageUnreadable,
            MemberCardError.LimitReached,
            MemberCardError.InvalidName,
            MemberCardError.NotFound,
        ).forEach {
            assertEquals(initial.copy(image = NewMemberCardImageUIModel.Unreadable), reduce(initial, prepared(it)))
        }
    }

    @Test
    fun `SaveStarted sets isSaving`() {
        assertEquals(ready.copy(isSaving = true), reduce(ready, NewMemberCardMutation.SaveStarted))
    }

    @Test
    fun `SaveFinished success sets isSaved and clears isSaving`() {
        assertEquals(
            ready.copy(isSaving = false, isSaved = true),
            reduce(ready.copy(isSaving = true), NewMemberCardMutation.SaveFinished(Outcome.Success(MemberCardId("n")))),
        )
    }

    @Test
    fun `SaveFinished LimitReached shows the limit dialog`() {
        assertEquals(
            ready.copy(showLimitDialog = true),
            reduce(ready.copy(isSaving = true), finished(MemberCardError.LimitReached)),
        )
    }

    @Test
    fun `SaveFinished StorageFailed shows the no space dialog and keeps the image`() {
        assertEquals(
            ready.copy(showNoSpaceDialog = true),
            reduce(ready.copy(isSaving = true), finished(MemberCardError.StorageFailed)),
        )
    }

    @Test
    fun `NoSpaceDialogDismissed hides the no space dialog and keeps the rest`() {
        val shown = ready.copy(showNoSpaceDialog = true)
        assertEquals(ready, reduce(shown, NewMemberCardMutation.NoSpaceDialogDismissed))
    }

    @Test
    fun `SaveFinished ImageUnreadable sets Unreadable`() {
        assertEquals(
            ready.copy(image = NewMemberCardImageUIModel.Unreadable),
            reduce(ready.copy(isSaving = true), finished(MemberCardError.ImageUnreadable)),
        )
    }

    @Test
    fun `SaveFinished InvalidName or NotFound only stops saving`() {
        listOf(MemberCardError.InvalidName, MemberCardError.NotFound).forEach {
            assertEquals(ready, reduce(ready.copy(isSaving = true), finished(it)))
        }
    }
}
