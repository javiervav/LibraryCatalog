package com.javiervav.librarycatalog.presentation.membercards

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.MemberCardError
import com.javiervav.librarycatalog.domain.model.MemberCardId
import com.javiervav.librarycatalog.domain.model.MemberCardModel
import com.javiervav.librarycatalog.domain.model.MemberCardRules
import com.javiervav.librarycatalog.domain.model.aMemberCardModel
import com.javiervav.librarycatalog.domain.repository.FakeMemberCardRepository
import com.javiervav.librarycatalog.domain.repository.MemberCardRepository
import com.javiervav.librarycatalog.domain.usecase.DeleteMemberCardUseCase
import com.javiervav.librarycatalog.domain.usecase.GetLastShownMemberCardUseCase
import com.javiervav.librarycatalog.domain.usecase.ObserveMemberCardsUseCase
import com.javiervav.librarycatalog.domain.usecase.RenameMemberCardUseCase
import com.javiervav.librarycatalog.domain.usecase.ReplaceMemberCardImageUseCase
import com.javiervav.librarycatalog.domain.usecase.SetLastShownMemberCardUseCase
import com.javiervav.librarycatalog.presentation.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Rule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MemberCardsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    /** Repository whose image replacement stays suspended until the test completes it. */
    private class ControlledRepository(val fake: FakeMemberCardRepository) : MemberCardRepository by fake {
        var gate: CompletableDeferred<Unit>? = null

        override suspend fun replaceImage(id: MemberCardId, sourceUri: String): Outcome<Unit, MemberCardError> {
            gate?.await()
            return fake.replaceImage(id, sourceUri)
        }
    }

    private val fake = FakeMemberCardRepository()
    private val repository = ControlledRepository(fake)

    private fun viewModel(source: MemberCardRepository = repository) = MemberCardsViewModel(
        ObserveMemberCardsUseCase(source),
        GetLastShownMemberCardUseCase(source),
        SetLastShownMemberCardUseCase(source),
        RenameMemberCardUseCase(source),
        ReplaceMemberCardImageUseCase(source),
        DeleteMemberCardUseCase(source),
    )

    private fun card(n: Int) = aMemberCardModel(
        id = MemberCardId("c$n"),
        name = "Card $n",
        imagePath = "/images/c$n",
    )

    private fun cards(count: Int): List<MemberCardModel> = (1..count).map(::card)

    private fun MemberCardsViewModel.content() = assertIs<MemberCardsUIState.Content>(state.value)

    @Test
    fun `starts in Loading before the first emission`() {
        val neverEmits = object : MemberCardRepository by fake {
            override fun observeCards() = emptyFlow<List<MemberCardModel>>()
        }

        assertEquals(MemberCardsUIState.Loading, viewModel(neverEmits).state.value)
    }

    @Test
    fun `no cards shows Empty`() {
        assertEquals(MemberCardsUIState.Empty, viewModel().state.value)
    }

    @Test
    fun `one card shows Content with that card and no last shown`() {
        fake.cards.value = cards(1)

        val content = viewModel().content()

        assertEquals(listOf("c1"), content.cards.map { it.id })
        assertEquals("c1", content.currentCardId)
        assertTrue(content.canAdd)
    }

    @Test
    fun `several cards open on the first one when there is no last shown`() {
        fake.cards.value = cards(3)

        val content = viewModel().content()

        assertEquals(listOf("c1", "c2", "c3"), content.cards.map { it.id })
        assertEquals("c1", content.currentCardId)
        assertEquals(MemberCardUIModel("c2", "Card 2", "/images/c2"), content.cards[1])
    }

    @Test
    fun `opens on the last shown card`() {
        fake.cards.value = cards(3)
        fake.lastShownCardId = MemberCardId("c3")

        assertEquals("c3", viewModel().content().currentCardId)
    }

    @Test
    fun `a last shown card that no longer exists opens the first one`() {
        fake.cards.value = cards(3)
        fake.lastShownCardId = MemberCardId("gone")

        assertEquals("c1", viewModel().content().currentCardId)
    }

    @Test
    fun `loading does not write the last shown card`() {
        fake.cards.value = cards(3)
        fake.lastShownCardId = MemberCardId("c2")

        viewModel()

        assertTrue(fake.setLastShownCalls.isEmpty())
    }

    @Test
    fun `canAdd is false with the maximum number of cards`() {
        fake.cards.value = cards(MemberCardRules.MAX_CARDS)

        assertEquals(false, viewModel().content().canAdd)
    }

    @Test
    fun `a card added while open becomes the current one`() {
        fake.cards.value = cards(2)
        val viewModel = viewModel()

        fake.cards.value = cards(3)

        assertEquals("c3", viewModel.content().currentCardId)
        assertTrue(fake.setLastShownCalls.isEmpty())
    }

    @Test
    fun `the first card added from Empty is shown`() {
        val viewModel = viewModel()
        assertEquals(MemberCardsUIState.Empty, viewModel.state.value)

        fake.cards.value = cards(1)

        assertEquals("c1", viewModel.content().currentCardId)
    }

    @Test
    fun `CardShown changes the current card and saves it as last shown`() {
        fake.cards.value = cards(3)
        val viewModel = viewModel()

        viewModel.onEvent(MemberCardsUIEvent.CardShown("c2"))

        assertEquals("c2", viewModel.content().currentCardId)
        assertEquals(listOf(MemberCardId("c2")), fake.setLastShownCalls)
        assertEquals(MemberCardId("c2"), fake.lastShownCardId)
    }

    @Test
    fun `CardShown of the current card is saved too`() {
        fake.cards.value = cards(2)
        val viewModel = viewModel()

        viewModel.onEvent(MemberCardsUIEvent.CardShown("c1"))

        assertEquals("c1", viewModel.content().currentCardId)
        assertEquals(listOf(MemberCardId("c1")), fake.setLastShownCalls)
    }

    @Test
    fun `CardShown of an absent card is ignored`() {
        fake.cards.value = cards(2)
        val viewModel = viewModel()
        val before = viewModel.state.value

        viewModel.onEvent(MemberCardsUIEvent.CardShown("gone"))

        assertEquals(before, viewModel.state.value)
        assertTrue(fake.setLastShownCalls.isEmpty())
    }

    @Test
    fun `every event is ignored in Empty`() {
        val viewModel = viewModel()

        viewModel.onEvent(MemberCardsUIEvent.CardShown("c1"))
        viewModel.onEvent(MemberCardsUIEvent.AddBlocked)
        viewModel.onEvent(MemberCardsUIEvent.DeleteClicked("c1"))
        viewModel.onEvent(MemberCardsUIEvent.DeleteConfirmed("c1"))
        viewModel.onEvent(MemberCardsUIEvent.RenameConfirmed("c1", "x"))
        viewModel.onEvent(MemberCardsUIEvent.ReplaceImage("c1", "/new"))
        viewModel.onEvent(MemberCardsUIEvent.DialogDismissed)

        assertEquals(MemberCardsUIState.Empty, viewModel.state.value)
        assertTrue(fake.setLastShownCalls.isEmpty())
        assertTrue(fake.deleteCalls.isEmpty())
        assertTrue(fake.renameCalls.isEmpty())
        assertTrue(fake.replaceImageCalls.isEmpty())
    }

    @Test
    fun `AddBlocked with the maximum opens the limit dialog and dismiss closes it`() {
        fake.cards.value = cards(MemberCardRules.MAX_CARDS)
        val viewModel = viewModel()

        viewModel.onEvent(MemberCardsUIEvent.AddBlocked)
        assertEquals(MemberCardsDialogUIModel.LimitReached, viewModel.content().dialog)

        viewModel.onEvent(MemberCardsUIEvent.DialogDismissed)
        assertNull(viewModel.content().dialog)
    }

    @Test
    fun `AddBlocked with room left shows no dialog`() {
        fake.cards.value = cards(2)
        val viewModel = viewModel()

        viewModel.onEvent(MemberCardsUIEvent.AddBlocked)

        assertNull(viewModel.content().dialog)
    }

    @Test
    fun `DeleteClicked opens the confirmation with the card name`() {
        fake.cards.value = cards(2)
        val viewModel = viewModel()

        viewModel.onEvent(MemberCardsUIEvent.DeleteClicked("c2"))

        assertEquals(MemberCardsDialogUIModel.ConfirmDelete("c2", "Card 2"), viewModel.content().dialog)
        assertTrue(fake.deleteCalls.isEmpty())
    }

    @Test
    fun `DeleteConfirmed closes the dialog, deletes and shows the neighbour on the right`() {
        fake.cards.value = cards(3)
        val viewModel = viewModel()
        viewModel.onEvent(MemberCardsUIEvent.CardShown("c2"))
        viewModel.onEvent(MemberCardsUIEvent.DeleteClicked("c2"))

        viewModel.onEvent(MemberCardsUIEvent.DeleteConfirmed("c2"))

        assertEquals(listOf(MemberCardId("c2")), fake.deleteCalls)
        val content = viewModel.content()
        assertEquals(listOf("c1", "c3"), content.cards.map { it.id })
        assertEquals("c3", content.currentCardId)
        assertNull(content.dialog)
    }

    @Test
    fun `deleting the last card shows the one on the left`() {
        fake.cards.value = cards(3)
        val viewModel = viewModel()
        viewModel.onEvent(MemberCardsUIEvent.CardShown("c3"))
        viewModel.onEvent(MemberCardsUIEvent.DeleteClicked("c3"))

        viewModel.onEvent(MemberCardsUIEvent.DeleteConfirmed("c3"))

        assertEquals("c2", viewModel.content().currentCardId)
    }

    @Test
    fun `deleting the only card shows Empty`() {
        fake.cards.value = cards(1)
        val viewModel = viewModel()
        viewModel.onEvent(MemberCardsUIEvent.DeleteClicked("c1"))

        viewModel.onEvent(MemberCardsUIEvent.DeleteConfirmed("c1"))

        assertEquals(MemberCardsUIState.Empty, viewModel.state.value)
    }

    @Test
    fun `DeleteConfirmed without the matching dialog does nothing`() {
        fake.cards.value = cards(2)
        val viewModel = viewModel()

        viewModel.onEvent(MemberCardsUIEvent.DeleteConfirmed("c1"))
        viewModel.onEvent(MemberCardsUIEvent.DeleteClicked("c1"))
        viewModel.onEvent(MemberCardsUIEvent.DeleteConfirmed("c2"))

        assertTrue(fake.deleteCalls.isEmpty())
        assertEquals(MemberCardsDialogUIModel.ConfirmDelete("c1", "Card 1"), viewModel.content().dialog)
    }

    @Test
    fun `dismissing the delete dialog does not delete`() {
        fake.cards.value = cards(2)
        val viewModel = viewModel()
        viewModel.onEvent(MemberCardsUIEvent.DeleteClicked("c1"))

        viewModel.onEvent(MemberCardsUIEvent.DialogDismissed)

        assertNull(viewModel.content().dialog)
        assertTrue(fake.deleteCalls.isEmpty())
        assertEquals(2, viewModel.content().cards.size)
    }

    @Test
    fun `RenameClicked opens the dialog with the current name`() {
        fake.cards.value = cards(2)
        val viewModel = viewModel()

        viewModel.onEvent(MemberCardsUIEvent.RenameClicked("c1"))

        assertEquals(MemberCardsDialogUIModel.Rename("c1", "Card 1"), viewModel.content().dialog)
    }

    @Test
    fun `RenameConfirmed closes the dialog and the new name arrives with the list`() {
        fake.cards.value = cards(2)
        val viewModel = viewModel()
        viewModel.onEvent(MemberCardsUIEvent.RenameClicked("c2"))

        viewModel.onEvent(MemberCardsUIEvent.RenameConfirmed("c2", "  Library  "))

        assertEquals(listOf(MemberCardId("c2") to "Library"), fake.renameCalls)
        val content = viewModel.content()
        assertNull(content.dialog)
        assertEquals("Library", content.cards[1].name)
        assertEquals("Card 1", content.cards[0].name)
    }

    @Test
    fun `RenameConfirmed with a blank name changes nothing and does not crash`() {
        fake.cards.value = cards(2)
        val viewModel = viewModel()
        viewModel.onEvent(MemberCardsUIEvent.RenameClicked("c1"))

        viewModel.onEvent(MemberCardsUIEvent.RenameConfirmed("c1", "   "))

        assertTrue(fake.renameCalls.isEmpty())
        val content = viewModel.content()
        assertNull(content.dialog)
        assertEquals(cards(2).map { it.name }, content.cards.map { it.name })
    }

    @Test
    fun `RenameConfirmed of a card deleted meanwhile changes nothing and does not crash`() {
        fake.cards.value = cards(2)
        val viewModel = viewModel()
        viewModel.onEvent(MemberCardsUIEvent.CardShown("c2"))
        viewModel.onEvent(MemberCardsUIEvent.RenameClicked("c2"))
        // The card is deleted elsewhere while the dialog is open: the reducer closes the dialog.
        fake.cards.value = listOf(card(1))
        assertNull(viewModel.content().dialog)

        viewModel.onEvent(MemberCardsUIEvent.RenameConfirmed("c2", "Library"))

        assertTrue(fake.renameCalls.isEmpty())
        assertEquals(listOf("Card 1"), viewModel.content().cards.map { it.name })
    }

    @Test
    fun `RenameConfirmed answered with NotFound is ignored`() {
        fake.cards.value = cards(2)
        val notFound = object : MemberCardRepository by fake {
            override suspend fun renameCard(id: MemberCardId, name: String) =
                Outcome.Failure(MemberCardError.NotFound)
        }
        val viewModel = viewModel(notFound)
        viewModel.onEvent(MemberCardsUIEvent.RenameClicked("c1"))
        val before = viewModel.content()

        viewModel.onEvent(MemberCardsUIEvent.RenameConfirmed("c1", "Library"))

        assertEquals(before.copy(dialog = null), viewModel.content())
    }

    @Test
    fun `RenameConfirmed without the matching dialog does nothing`() {
        fake.cards.value = cards(2)
        val viewModel = viewModel()
        viewModel.onEvent(MemberCardsUIEvent.RenameClicked("c1"))

        viewModel.onEvent(MemberCardsUIEvent.RenameConfirmed("c2", "Library"))

        assertTrue(fake.renameCalls.isEmpty())
        assertEquals(MemberCardsDialogUIModel.Rename("c1", "Card 1"), viewModel.content().dialog)
    }

    @Test
    fun `ReplaceImage shows the skeleton while it runs and the new path afterwards`() {
        fake.cards.value = cards(2)
        val gate = CompletableDeferred<Unit>()
        repository.gate = gate
        val viewModel = viewModel()

        viewModel.onEvent(MemberCardsUIEvent.ReplaceImage("c2", "/picked"))
        assertEquals("c2", viewModel.content().replacingCardId)

        gate.complete(Unit)

        val content = viewModel.content()
        assertNull(content.replacingCardId)
        assertEquals("/picked", content.cards[1].imagePath)
        assertEquals(listOf(MemberCardId("c2") to "/picked"), fake.replaceImageCalls)
        assertEquals("Card 2", content.cards[1].name)
        assertEquals(listOf("c1", "c2"), content.cards.map { it.id })
    }

    @Test
    fun `a failed ReplaceImage goes back to the previous state without changes`() {
        fake.cards.value = cards(2)
        val viewModel = viewModel()
        val before = viewModel.content()

        for (failure in listOf(MemberCardError.ImageUnreadable, MemberCardError.StorageFailed)) {
            fake.replaceImageFailure = failure
            viewModel.onEvent(MemberCardsUIEvent.ReplaceImage("c1", "/picked"))
            assertEquals(before, viewModel.content())
        }

        assertEquals(2, fake.replaceImageCalls.size)
    }

    @Test
    fun `a second ReplaceImage while one is running is ignored`() {
        fake.cards.value = cards(2)
        repository.gate = CompletableDeferred()
        val viewModel = viewModel()

        viewModel.onEvent(MemberCardsUIEvent.ReplaceImage("c1", "/first"))
        viewModel.onEvent(MemberCardsUIEvent.ReplaceImage("c2", "/second"))

        assertEquals("c1", viewModel.content().replacingCardId)
        repository.gate?.complete(Unit)
        assertEquals(listOf(MemberCardId("c1") to "/first"), fake.replaceImageCalls)
    }

    @Test
    fun `ReplaceImage of an absent card is ignored`() {
        fake.cards.value = cards(1)
        val viewModel = viewModel()
        val before = viewModel.state.value

        viewModel.onEvent(MemberCardsUIEvent.ReplaceImage("gone", "/picked"))

        assertEquals(before, viewModel.state.value)
        assertTrue(fake.replaceImageCalls.isEmpty())
    }

    @Test
    fun `a card deleted while its image is replaced leaves no replacing marker`() {
        fake.cards.value = cards(2)
        val gate = CompletableDeferred<Unit>()
        repository.gate = gate
        val viewModel = viewModel()
        viewModel.onEvent(MemberCardsUIEvent.ReplaceImage("c2", "/picked"))

        fake.cards.value = listOf(card(1))
        gate.complete(Unit)

        val content = viewModel.content()
        assertNull(content.replacingCardId)
        assertEquals(listOf("c1"), content.cards.map { it.id })
    }
}
