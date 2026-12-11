package com.javiervav.librarycatalog.presentation.newmembercard

import androidx.lifecycle.viewModelScope
import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.MemberCardError
import com.javiervav.librarycatalog.domain.model.MemberCardId
import com.javiervav.librarycatalog.domain.model.MemberCardModel
import com.javiervav.librarycatalog.domain.model.MemberCardRules
import com.javiervav.librarycatalog.domain.model.PreparedImageModel
import com.javiervav.librarycatalog.domain.model.aMemberCardModel
import com.javiervav.librarycatalog.domain.repository.FakeMemberCardRepository
import com.javiervav.librarycatalog.domain.repository.MemberCardRepository
import com.javiervav.librarycatalog.domain.usecase.AddMemberCardUseCase
import com.javiervav.librarycatalog.domain.usecase.ObserveMemberCardsUseCase
import com.javiervav.librarycatalog.domain.usecase.PrepareMemberCardImageUseCase
import com.javiervav.librarycatalog.presentation.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Rule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NewMemberCardViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    /**
     * Repository whose preparation and addition can stay suspended until the test completes
     * them. A source URI listed in [prepareGates] waits for its gate; the result is the
     * path "/prepared/<uri>" unless the fake forces another one.
     */
    private class ControlledRepository(val fake: FakeMemberCardRepository) : MemberCardRepository by fake {
        val prepareGates = mutableMapOf<String, CompletableDeferred<Unit>>()
        var addGate: CompletableDeferred<Unit>? = null
        var forcedPrepare: Outcome<PreparedImageModel, MemberCardError>? = null

        override suspend fun prepareImage(sourceUri: String): Outcome<PreparedImageModel, MemberCardError> {
            fake.prepareImage(sourceUri)
            prepareGates[sourceUri]?.await()
            return forcedPrepare ?: Outcome.Success(PreparedImageModel("/prepared/$sourceUri"))
        }

        override suspend fun addCard(name: String, image: PreparedImageModel): Outcome<MemberCardId, MemberCardError> {
            addGate?.await()
            return fake.addCard(name, image)
        }
    }

    private val fake = FakeMemberCardRepository()
    private val repository = ControlledRepository(fake)

    private fun viewModel(source: MemberCardRepository = repository, uri: String = "content://a") =
        NewMemberCardViewModel(
            uri,
            ObserveMemberCardsUseCase(source),
            PrepareMemberCardImageUseCase(source),
            AddMemberCardUseCase(source),
        )

    private fun ready(path: String) = NewMemberCardImageUIModel.Ready(path)

    @Test
    fun `before the image is prepared the state is Preparing with no names`() {
        val gate = CompletableDeferred<Unit>()
        repository.prepareGates["content://a"] = gate
        val neverEmits = object : MemberCardRepository by repository {
            override fun observeCards() = emptyFlow<List<MemberCardModel>>()
        }

        val state = viewModel(neverEmits).state.value

        assertEquals(NewMemberCardUIState(), state)
        assertEquals(NewMemberCardImageUIModel.Preparing, state.image)
        assertNull(state.existingNames)
    }

    @Test
    fun `prepares the source URI on creation`() {
        val viewModel = viewModel()

        assertEquals(listOf("content://a"), fake.prepareImageCalls)
        assertEquals(ready("/prepared/content://a"), viewModel.state.value.image)
    }

    @Test
    fun `an unreadable image on creation shows Unreadable without dialog`() {
        repository.forcedPrepare = Outcome.Failure(MemberCardError.ImageUnreadable)

        val state = viewModel().state.value

        assertEquals(NewMemberCardImageUIModel.Unreadable, state.image)
        assertFalse(state.showNoSpaceDialog)
    }

    @Test
    fun `no space on creation shows Unreadable and the no space dialog`() {
        repository.forcedPrepare = Outcome.Failure(MemberCardError.StorageFailed)

        val state = viewModel().state.value

        assertEquals(NewMemberCardImageUIModel.Unreadable, state.image)
        assertTrue(state.showNoSpaceDialog)
    }

    @Test
    fun `existing names come from the observed cards`() {
        fake.cards.value = listOf(aMemberCardModel(name = "Tarjeta 1"), aMemberCardModel(id = MemberCardId("x"), name = "Hijo"))
        val viewModel = viewModel()

        assertEquals(listOf("Tarjeta 1", "Hijo"), viewModel.state.value.existingNames)

        fake.cards.value = emptyList()

        assertEquals(emptyList(), viewModel.state.value.existingNames)
    }

    @Test
    fun `ChangeImage prepares the new image`() {
        val viewModel = viewModel()

        viewModel.onEvent(NewMemberCardUIEvent.ChangeImage("content://b"))

        assertEquals(listOf("content://a", "content://b"), fake.prepareImageCalls)
        assertEquals(ready("/prepared/content://b"), viewModel.state.value.image)
    }

    @Test
    fun `ChangeImage after an unreadable image can recover`() {
        repository.forcedPrepare = Outcome.Failure(MemberCardError.ImageUnreadable)
        val viewModel = viewModel()
        repository.forcedPrepare = null

        viewModel.onEvent(NewMemberCardUIEvent.ChangeImage("content://b"))

        assertEquals(ready("/prepared/content://b"), viewModel.state.value.image)
    }

    @Test
    fun `ChangeImage cancels the preparation in progress and only the last one counts`() {
        val gateA = CompletableDeferred<Unit>()
        repository.prepareGates["content://a"] = gateA
        val viewModel = viewModel()
        assertEquals(NewMemberCardImageUIModel.Preparing, viewModel.state.value.image)

        viewModel.onEvent(NewMemberCardUIEvent.ChangeImage("content://b"))
        assertEquals(ready("/prepared/content://b"), viewModel.state.value.image)

        // The old preparation is cancelled: completing it changes nothing.
        gateA.complete(Unit)

        assertEquals(ready("/prepared/content://b"), viewModel.state.value.image)
    }

    @Test
    fun `a preparation cancelled by ChangeImage never shows Unreadable`() {
        val gateA = CompletableDeferred<Unit>()
        val gateB = CompletableDeferred<Unit>()
        repository.prepareGates["content://a"] = gateA
        repository.prepareGates["content://b"] = gateB
        repository.forcedPrepare = Outcome.Failure(MemberCardError.ImageUnreadable)
        val viewModel = viewModel()

        viewModel.onEvent(NewMemberCardUIEvent.ChangeImage("content://b"))
        gateA.complete(Unit)

        // Still waiting for the second one, with no result of the first one.
        assertEquals(NewMemberCardImageUIModel.Preparing, viewModel.state.value.image)
        assertFalse(viewModel.state.value.showNoSpaceDialog)

        repository.forcedPrepare = null
        gateB.complete(Unit)

        assertEquals(ready("/prepared/content://b"), viewModel.state.value.image)
    }

    @Test
    fun `Save adds the card with the normalized name and sets isSaved`() {
        val viewModel = viewModel()

        viewModel.onEvent(NewMemberCardUIEvent.Save("  Mi tarjeta  "))

        assertEquals(
            listOf("Mi tarjeta" to PreparedImageModel("/prepared/content://a")),
            fake.addCardCalls,
        )
        val state = viewModel.state.value
        assertTrue(state.isSaved)
        assertFalse(state.isSaving)
        assertEquals(listOf("Mi tarjeta"), state.existingNames)
    }

    @Test
    fun `Save with a blank name does not crash and changes nothing visible`() {
        val viewModel = viewModel()

        viewModel.onEvent(NewMemberCardUIEvent.Save("   "))

        assertTrue(fake.addCardCalls.isEmpty())
        val state = viewModel.state.value
        assertFalse(state.isSaving)
        assertFalse(state.isSaved)
        assertEquals(ready("/prepared/content://a"), state.image)
    }

    @Test
    fun `Save is ignored while the image is preparing`() {
        repository.prepareGates["content://a"] = CompletableDeferred()
        val viewModel = viewModel()

        viewModel.onEvent(NewMemberCardUIEvent.Save("Name"))

        assertTrue(fake.addCardCalls.isEmpty())
        assertFalse(viewModel.state.value.isSaving)
    }

    @Test
    fun `Save is ignored when the image is unreadable`() {
        repository.forcedPrepare = Outcome.Failure(MemberCardError.ImageUnreadable)
        val viewModel = viewModel()

        viewModel.onEvent(NewMemberCardUIEvent.Save("Name"))

        assertTrue(fake.addCardCalls.isEmpty())
    }

    @Test
    fun `two Save in a row make a single call`() {
        val gate = CompletableDeferred<Unit>()
        repository.addGate = gate
        val viewModel = viewModel()

        viewModel.onEvent(NewMemberCardUIEvent.Save("Name"))
        assertTrue(viewModel.state.value.isSaving)
        viewModel.onEvent(NewMemberCardUIEvent.Save("Name"))
        gate.complete(Unit)

        assertEquals(1, fake.addCardCalls.size)
        assertTrue(viewModel.state.value.isSaved)
    }

    @Test
    fun `Save after saved is ignored`() {
        val viewModel = viewModel()
        viewModel.onEvent(NewMemberCardUIEvent.Save("Name"))

        viewModel.onEvent(NewMemberCardUIEvent.Save("Name"))

        assertEquals(1, fake.addCardCalls.size)
    }

    @Test
    fun `ChangeImage is ignored while saving and after saved`() {
        val gate = CompletableDeferred<Unit>()
        repository.addGate = gate
        val viewModel = viewModel()
        viewModel.onEvent(NewMemberCardUIEvent.Save("Name"))

        viewModel.onEvent(NewMemberCardUIEvent.ChangeImage("content://b"))
        gate.complete(Unit)
        viewModel.onEvent(NewMemberCardUIEvent.ChangeImage("content://c"))

        assertEquals(listOf("content://a"), fake.prepareImageCalls)
        assertEquals(ready("/prepared/content://a"), viewModel.state.value.image)
    }

    @Test
    fun `reaching the limit on save shows the limit dialog`() {
        fake.cards.value = (1..MemberCardRules.MAX_CARDS).map { aMemberCardModel(id = MemberCardId("c$it"), name = "C$it") }
        val viewModel = viewModel()

        viewModel.onEvent(NewMemberCardUIEvent.Save("Name"))

        val state = viewModel.state.value
        assertTrue(state.showLimitDialog)
        assertFalse(state.isSaving)
        assertFalse(state.isSaved)
    }

    @Test
    fun `no space on save shows the dialog and keeps the image so Save works again`() {
        fake.addCardFailure = MemberCardError.StorageFailed
        val viewModel = viewModel()

        viewModel.onEvent(NewMemberCardUIEvent.Save("Name"))

        val failed = viewModel.state.value
        assertTrue(failed.showNoSpaceDialog)
        assertFalse(failed.isSaving)
        assertEquals(ready("/prepared/content://a"), failed.image)

        viewModel.onEvent(NewMemberCardUIEvent.NoSpaceDialogDismissed)
        assertFalse(viewModel.state.value.showNoSpaceDialog)

        fake.addCardFailure = null
        viewModel.onEvent(NewMemberCardUIEvent.Save("Name"))

        assertEquals(2, fake.addCardCalls.size)
        assertTrue(viewModel.state.value.isSaved)
    }

    @Test
    fun `an image that disappeared on save becomes Unreadable`() {
        fake.addCardFailure = MemberCardError.ImageUnreadable
        val viewModel = viewModel()

        viewModel.onEvent(NewMemberCardUIEvent.Save("Name"))

        val state = viewModel.state.value
        assertEquals(NewMemberCardImageUIModel.Unreadable, state.image)
        assertFalse(state.isSaving)
    }

    @Test
    fun `NoSpaceDialogDismissed closes the dialog opened on preparing`() {
        repository.forcedPrepare = Outcome.Failure(MemberCardError.StorageFailed)
        val viewModel = viewModel()
        assertTrue(viewModel.state.value.showNoSpaceDialog)

        viewModel.onEvent(NewMemberCardUIEvent.NoSpaceDialogDismissed)

        assertFalse(viewModel.state.value.showNoSpaceDialog)
        assertEquals(NewMemberCardImageUIModel.Unreadable, viewModel.state.value.image)
    }

    @Test
    fun `SaveFinished is sent even if the scope is cancelled while saving`() {
        val gate = CompletableDeferred<Unit>()
        repository.addGate = gate
        val viewModel = viewModel()
        viewModel.onEvent(NewMemberCardUIEvent.Save("Name"))
        assertTrue(viewModel.state.value.isSaving)

        // Same as leaving the screen: the write runs in NonCancellable and is not cut.
        viewModel.viewModelScope.cancel()
        gate.complete(Unit)

        val state = viewModel.state.value
        assertFalse(state.isSaving)
        assertTrue(state.isSaved)
        assertEquals(1, fake.addCardCalls.size)
    }
}
