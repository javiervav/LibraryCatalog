package com.javiervav.librarycatalog.data.repository

import com.javiervav.librarycatalog.data.datasource.local.FakeMemberCardImagePreparer
import com.javiervav.librarycatalog.data.datasource.local.FakeMemberCardsLocalDataSource
import com.javiervav.librarycatalog.data.datasource.local.FileMemberCardImageStore
import com.javiervav.librarycatalog.data.datasource.local.MemberCardDirectories
import com.javiervav.librarycatalog.data.datasource.local.MemberCardEntity
import com.javiervav.librarycatalog.data.datasource.local.MemberCardsLocalDataSource
import com.javiervav.librarycatalog.data.datasource.local.UnreadableImageException
import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.MemberCardError
import com.javiervav.librarycatalog.domain.model.MemberCardId
import com.javiervav.librarycatalog.domain.model.MemberCardRules
import com.javiervav.librarycatalog.domain.model.PreparedImageModel
import java.io.File
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultMemberCardRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val directories by lazy {
        MemberCardDirectories(
            cards = File(folder.root, "member_cards"),
            pending = File(folder.root, "member_card_pending"),
        )
    }
    private val store by lazy { FileMemberCardImageStore(directories) }
    private val local = FakeMemberCardsLocalDataSource()
    private val preparer = FakeMemberCardImagePreparer()

    private fun TestScope.repository(source: MemberCardsLocalDataSource = local) =
        DefaultMemberCardRepository(source, store, preparer, StandardTestDispatcher(testScheduler))

    private fun cardFiles(): Set<String> = directories.cards.listFiles().orEmpty().map { it.name }.toSet()

    private fun pendingFiles(): List<File> = directories.pending.listFiles().orEmpty().toList()

    private suspend fun DefaultMemberCardRepository.add(name: String, uri: String = "content://x/1"): MemberCardId {
        val prepared = (prepareImage(uri) as Outcome.Success).value
        return (addCard(name, prepared) as Outcome.Success).value
    }

    // observeCards

    @Test
    fun observeCardsEmitsInOrderOfAdditionWithTheAbsoluteImagePath() = runTest {
        val repository = repository()
        val first = repository.add("A")
        val second = repository.add("B")

        val cards = repository.observeCards().first()

        assertEquals(listOf(first, second), cards.map { it.id })
        assertEquals(listOf("A", "B"), cards.map { it.name })
        cards.forEachIndexed { index, card ->
            assertEquals(store.cardFile(local.stored[index].imageFile).absolutePath, card.imagePath)
            assertTrue(File(card.imagePath).isFile)
        }
    }

    // prepareImage

    @Test
    fun prepareImageSucceedsWithAnExistingFileInThePendingDirectory() = runTest {
        val repository = repository()

        val result = repository.prepareImage("content://x/1") as Outcome.Success

        val file = File(result.value.path)
        assertEquals(directories.pending, file.parentFile)
        assertEquals("image", file.readText())
        assertEquals(listOf("content://x/1"), preparer.calls.map { it.first })
    }

    @Test
    fun prepareImageDeletesThePreviousPendingFile() = runTest {
        val repository = repository()
        val first = (repository.prepareImage("content://x/1") as Outcome.Success).value

        repository.prepareImage("content://x/2")

        assertFalse(File(first.path).exists())
        assertEquals(1, pendingFiles().size)
    }

    @Test
    fun prepareImageUnreadableLeavesNoPendingFile() = runTest {
        preparer.failure = UnreadableImageException()
        preparer.writeBeforeFailing = true

        val result = repository().prepareImage("content://x/1")

        assertEquals(Outcome.Failure(MemberCardError.ImageUnreadable), result)
        assertTrue(pendingFiles().isEmpty())
    }

    @Test
    fun prepareImageIOExceptionIsStorageFailedAndLeavesNoPendingFile() = runTest {
        preparer.failure = IOException("full")
        preparer.writeBeforeFailing = true

        val result = repository().prepareImage("content://x/1")

        assertEquals(Outcome.Failure(MemberCardError.StorageFailed), result)
        assertTrue(pendingFiles().isEmpty())
    }

    @Test
    fun prepareImageDoesNotCatchUnexpectedExceptionsButDeletesTheFile() = runTest {
        preparer.failure = IllegalStateException("boom")
        preparer.writeBeforeFailing = true

        assertFailsWith<IllegalStateException> { repository().prepareImage("content://x/1") }

        assertTrue(pendingFiles().isEmpty())
    }

    @Test
    fun prepareImageRethrowsCancellationAndLeavesNoPendingFile() = runTest {
        preparer.failure = CancellationException("cancelled")
        preparer.writeBeforeFailing = true

        assertFailsWith<CancellationException> { repository().prepareImage("content://x/1") }

        assertTrue(pendingFiles().isEmpty())
    }

    @Test
    fun prepareImageToleratesAnOrphanPendingFileLeftByAnEarlierFailure() = runTest {
        directories.pending.mkdirs()
        File(directories.pending, "orphan").writeText("old")

        val result = repository().prepareImage("content://x/1")

        assertTrue(result is Outcome.Success)
        assertEquals(1, pendingFiles().size)
        assertFalse(File(directories.pending, "orphan").exists())
    }

    // addCard

    @Test
    fun addCardSavesTheRowMovesTheFileAndKeepsOnlyThatFile() = runTest {
        val repository = repository()
        val prepared = (repository.prepareImage("content://x/1") as Outcome.Success).value

        val result = repository.addCard("Mine", prepared) as Outcome.Success

        assertEquals(1, local.stored.size)
        assertEquals(result.value.value, local.stored.single().id)
        assertEquals("Mine", local.stored.single().name)
        assertFalse(File(prepared.path).exists())
        assertEquals(setOf(local.stored.single().imageFile), cardFiles())
        assertEquals("image", store.cardFile(local.stored.single().imageFile).readText())
    }

    @Test
    fun addCardWithFiveCardsIsLimitReachedWithNoRowAndNoPromotedFile() = runTest {
        val repository = repository()
        repeat(MemberCardRules.MAX_CARDS) { repository.add("C$it") }
        val filesBefore = cardFiles()
        val prepared = (repository.prepareImage("content://x/6") as Outcome.Success).value

        val result = repository.addCard("Sixth", prepared)

        assertEquals(Outcome.Failure(MemberCardError.LimitReached), result)
        assertEquals(MemberCardRules.MAX_CARDS, local.stored.size)
        assertEquals(filesBefore, cardFiles())
        assertFalse(File(prepared.path).exists())
    }

    @Test
    fun twoAddsAtTheSameTimeWithFourCardsNeverExceedTheLimit() = runTest {
        val repository = repository()
        repeat(MemberCardRules.MAX_CARDS - 1) { repository.add("C$it") }
        val a = (repository.prepareImage("content://x/a") as Outcome.Success).value
        val resultA = CompletableDeferred<Outcome<MemberCardId, MemberCardError>>()
        val resultB = CompletableDeferred<Outcome<MemberCardId, MemberCardError>>()
        // The second image is made by hand because prepareImage empties the pending directory.
        val bFile = File(directories.pending, "second").also { it.writeText("image") }

        launch { resultA.complete(repository.addCard("A", a)) }
        launch { resultB.complete(repository.addCard("B", PreparedImageModel(bFile.absolutePath))) }
        advanceUntilIdle()

        val outcomes = listOf(resultA.await(), resultB.await())
        assertEquals(1, outcomes.count { it is Outcome.Success })
        // The loser fails with LimitReached, or with ImageUnreadable when the winner's cleanup already
        // removed its pending file (ADR-041, point 6); it never saves a sixth card.
        assertEquals(1, outcomes.count { it is Outcome.Failure })
        assertEquals(MemberCardRules.MAX_CARDS, local.stored.size)
        assertEquals(local.stored.map { it.imageFile }.toSet(), cardFiles())
    }

    @Test
    fun addCardWithoutThePreparedFileIsImageUnreadable() = runTest {
        val repository = repository()

        val result = repository.addCard("Name", PreparedImageModel(File(directories.pending, "gone").absolutePath))

        assertEquals(Outcome.Failure(MemberCardError.ImageUnreadable), result)
        assertTrue(local.stored.isEmpty())
    }

    @Test
    fun addCardWhenTheInsertFailsUnexpectedlyDeletesThePromotedAndThePendingFile() = runTest {
        val repository = repository(FailingInsertSource(local))
        val prepared = (repository.prepareImage("content://x/1") as Outcome.Success).value

        assertFailsWith<IllegalStateException> { repository.addCard("Name", prepared) }

        assertTrue(cardFiles().isEmpty())
        assertFalse(File(prepared.path).exists())
        assertTrue(local.stored.isEmpty())
    }

    @Test
    fun addCardWhenMovingTheFileFailsIsStorageFailedAndSavesNothing() = runTest {
        val repository = repository()
        val prepared = (repository.prepareImage("content://x/1") as Outcome.Success).value
        // A regular file where the cards directory should be makes the move fail with IOException.
        directories.cards.parentFile?.mkdirs()
        directories.cards.writeText("not a directory")

        val result = repository.addCard("Name", prepared)

        assertEquals(Outcome.Failure(MemberCardError.StorageFailed), result)
        assertTrue(local.stored.isEmpty())
        assertFalse(File(prepared.path).exists())
    }

    // The race flagged by the M2 review

    @Test
    fun aCleanupStartedByAnotherOperationDoesNotDeleteTheFileOfASaveInProgress() = runTest {
        val gated = GatedInsertSource(local)
        val repository = repository(gated)
        val existing = repository.add("Existing")
        val prepared = (repository.prepareImage("content://x/2") as Outcome.Success).value
        gated.gateNextInsert()

        val adding = launch { repository.addCard("New", prepared) }
        val deleting = launch { repository.deleteCard(existing) }
        try {
            runCurrent()
            // The save has promoted its file and waits to insert the row; the delete waits for the lock.
            assertTrue(gated.insertStarted.isCompleted)
            val promotedWhileWaiting = cardFiles() - local.stored.map { it.imageFile }.toSet()
            assertEquals(1, promotedWhileWaiting.size)
            assertEquals(1, local.stored.size)
        } finally {
            gated.releaseInsert()
        }
        advanceUntilIdle()
        adding.join()
        deleting.join()

        assertEquals(listOf("New"), local.stored.map { it.name })
        assertEquals(local.stored.map { it.imageFile }.toSet(), cardFiles())
        assertEquals("image", store.cardFile(local.stored.single().imageFile).readText())
    }

    @Test
    fun prepareImageWaitsForASaveInProgressSoItDoesNotEmptyItsPendingFile() = runTest {
        val gated = GatedInsertSource(local)
        val repository = repository(gated)
        val prepared = (repository.prepareImage("content://x/1") as Outcome.Success).value
        gated.gateNextInsert()

        val adding = launch { repository.addCard("New", prepared) }
        val preparing = launch { repository.prepareImage("content://x/2") }
        try {
            runCurrent()
            assertTrue(gated.insertStarted.isCompleted)
            assertEquals(1, preparer.calls.size) // the second prepare has not started
        } finally {
            gated.releaseInsert()
        }
        advanceUntilIdle()
        adding.join()
        preparing.join()

        assertEquals(1, local.stored.size)
        assertTrue(store.cardFile(local.stored.single().imageFile).isFile)
    }

    // renameCard

    @Test
    fun renameCardChangesOnlyTheNameAndKeepsFileAndPosition() = runTest {
        val repository = repository()
        val first = repository.add("A")
        repository.add("B")
        val before = local.stored.first()

        val result = repository.renameCard(first, "Renamed")

        assertEquals(Outcome.Success(Unit), result)
        assertEquals(before.copy(name = "Renamed"), local.stored.first())
        assertEquals(listOf("Renamed", "B"), repository.observeCards().first().map { it.name })
    }

    @Test
    fun renameCardOfAMissingCardIsNotFound() = runTest {
        val result = repository().renameCard(MemberCardId("missing"), "Name")

        assertEquals(Outcome.Failure(MemberCardError.NotFound), result)
    }

    // replaceImage

    @Test
    fun replaceImageSwapsTheFileAndDeletesThePreviousOneKeepingNameAndPosition() = runTest {
        val repository = repository()
        val first = repository.add("A")
        repository.add("B")
        val before = local.stored.first()
        preparer.content = "new image"

        val result = repository.replaceImage(first, "content://x/new")

        assertEquals(Outcome.Success(Unit), result)
        val after = local.stored.first()
        assertEquals(before.id, after.id)
        assertEquals(before.name, after.name)
        assertEquals(before.position, after.position)
        assertNotEquals(before.imageFile, after.imageFile)
        assertFalse(store.cardFile(before.imageFile).exists())
        assertEquals("new image", store.cardFile(after.imageFile).readText())
        assertEquals(local.stored.map { it.imageFile }.toSet(), cardFiles())
        assertTrue(pendingFiles().isEmpty())
    }

    @Test
    fun replaceImageUnreadableLeavesTheCardAndItsFileUntouched() = runTest {
        val repository = repository()
        val id = repository.add("A")
        val before = local.stored.single()
        preparer.failure = UnreadableImageException()
        preparer.writeBeforeFailing = true

        val result = repository.replaceImage(id, "content://x/bad")

        assertEquals(Outcome.Failure(MemberCardError.ImageUnreadable), result)
        assertEquals(before, local.stored.single())
        assertEquals("image", store.cardFile(before.imageFile).readText())
        assertTrue(pendingFiles().isEmpty())
    }

    @Test
    fun replaceImageIOExceptionIsStorageFailedAndTheCardDoesNotChange() = runTest {
        val repository = repository()
        val id = repository.add("A")
        val before = local.stored.single()
        preparer.failure = IOException("full")

        val result = repository.replaceImage(id, "content://x/1")

        assertEquals(Outcome.Failure(MemberCardError.StorageFailed), result)
        assertEquals(before, local.stored.single())
        assertTrue(store.cardFile(before.imageFile).isFile)
    }

    @Test
    fun replaceImageOfAMissingCardIsNotFoundAndDeletesThePromotedFile() = runTest {
        val repository = repository()
        val other = repository.add("A")

        val result = repository.replaceImage(MemberCardId("missing"), "content://x/1")

        assertEquals(Outcome.Failure(MemberCardError.NotFound), result)
        assertEquals(local.stored.map { it.imageFile }.toSet(), cardFiles())
        assertEquals(other.value, local.stored.single().id)
        assertTrue(pendingFiles().isEmpty())
    }

    @Test
    fun replaceImageKeepsThePreviousFileWhileTheSwapDoesNotHappen() = runTest {
        val repository = repository(FailingReplaceSource(local))
        val id = repository.add("A")
        val before = local.stored.single()

        assertFailsWith<IllegalStateException> { repository.replaceImage(id, "content://x/1") }

        assertEquals(before, local.stored.single())
        assertEquals(setOf(before.imageFile), cardFiles())
    }

    // deleteCard

    @Test
    fun deleteCardRemovesTheRowAndItsFile() = runTest {
        val repository = repository()
        val first = repository.add("A")
        repository.add("B")
        val firstFile = local.stored.first().imageFile

        repository.deleteCard(first)

        assertEquals(listOf("B"), local.stored.map { it.name })
        assertFalse(store.cardFile(firstFile).exists())
        assertEquals(local.stored.map { it.imageFile }.toSet(), cardFiles())
    }

    @Test
    fun deleteCardIsIdempotent() = runTest {
        val repository = repository()
        val id = repository.add("A")

        repository.deleteCard(id)
        repository.deleteCard(id)
        repository.deleteCard(MemberCardId("missing"))

        assertTrue(local.stored.isEmpty())
        assertTrue(cardFiles().isEmpty())
    }

    // orphans

    @Test
    fun anOrphanFileInTheCardsDirectoryIsRemovedAfterAddReplaceAndDelete() = runTest {
        val repository = repository()
        directories.cards.mkdirs()

        File(directories.cards, "orphan-1").writeText("x")
        val first = repository.add("A")
        assertFalse(File(directories.cards, "orphan-1").exists())

        File(directories.cards, "orphan-2").writeText("x")
        repository.replaceImage(first, "content://x/2")
        assertFalse(File(directories.cards, "orphan-2").exists())

        File(directories.cards, "orphan-3").writeText("x")
        repository.deleteCard(first)
        assertFalse(File(directories.cards, "orphan-3").exists())
        assertTrue(cardFiles().isEmpty())
    }

    // last shown

    @Test
    fun lastShownCardIsSavedAndRead() = runTest {
        val repository = repository()
        val id = repository.add("A")
        assertNull(repository.getLastShownCardId())

        repository.setLastShownCard(id)

        assertEquals(id, repository.getLastShownCardId())
    }

    @Test
    fun lastShownCardThatNoLongerExistsIsNull() = runTest {
        val repository = repository()
        val id = repository.add("A")
        repository.setLastShownCard(id)

        repository.deleteCard(id)

        assertNull(repository.getLastShownCardId())
    }

    @Test
    fun settingTheLastShownCardDoesNotMakeObserveCardsEmitAgain() = runTest {
        val repository = repository()
        val id = repository.add("A")
        val emissions = mutableListOf<Int>()
        val job = launch { repository.observeCards().collect { emissions += it.size } }
        runCurrent()

        repository.setLastShownCard(id)
        advanceUntilIdle()
        job.cancel()

        assertEquals(listOf(1), emissions)
    }

    // Test doubles

    /** Delegates to the fake but can hold the next insert until released. */
    private class GatedInsertSource(private val delegate: FakeMemberCardsLocalDataSource) :
        MemberCardsLocalDataSource by delegate {
        val insertStarted = CompletableDeferred<Unit>()
        private val release = CompletableDeferred<Unit>()
        private var gated = false

        fun gateNextInsert() {
            gated = true
        }

        fun releaseInsert() {
            release.complete(Unit)
        }

        override suspend fun insertIfBelowLimit(id: String, name: String, imageFile: String, maxCards: Int): Boolean {
            if (gated) {
                gated = false
                insertStarted.complete(Unit)
                release.await()
            }
            return delegate.insertIfBelowLimit(id, name, imageFile, maxCards)
        }
    }

    private class FailingInsertSource(private val delegate: FakeMemberCardsLocalDataSource) :
        MemberCardsLocalDataSource by delegate {
        override suspend fun insertIfBelowLimit(id: String, name: String, imageFile: String, maxCards: Int): Boolean =
            throw IllegalStateException("database failure")
    }

    private class FailingReplaceSource(private val delegate: FakeMemberCardsLocalDataSource) :
        MemberCardsLocalDataSource by delegate {
        override suspend fun replaceImageFile(id: String, imageFile: String): String? =
            throw IllegalStateException("database failure")
    }
}
