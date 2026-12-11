package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.MemberCardError
import com.javiervav.librarycatalog.domain.model.MemberCardId
import com.javiervav.librarycatalog.domain.model.MemberCardModel
import com.javiervav.librarycatalog.domain.model.MemberCardRules
import com.javiervav.librarycatalog.domain.model.PreparedImageModel
import com.javiervav.librarycatalog.domain.model.aMemberCardModel
import com.javiervav.librarycatalog.domain.repository.FakeMemberCardRepository
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class MemberCardUseCasesTest {
    private val repository = FakeMemberCardRepository()
    private val image = PreparedImageModel("/prepared/a")

    @Test
    fun `ObserveMemberCards emits the list on every change`() = runTest {
        val emissions = mutableListOf<List<MemberCardModel>>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) {
            ObserveMemberCardsUseCase(repository)().toList(emissions)
        }
        val first = aMemberCardModel(id = MemberCardId("a"))
        repository.cards.value = listOf(first)
        job.cancel()

        assertEquals(listOf(emptyList(), listOf(first)), emissions)
    }

    @Test
    fun `GetLastShown and SetLastShown forward to the repository`() = runTest {
        val card = aMemberCardModel(id = MemberCardId("a"))
        repository.cards.value = listOf(card)

        SetLastShownMemberCardUseCase(repository)(card.id)

        assertEquals(listOf(card.id), repository.setLastShownCalls)
        assertEquals(card.id, GetLastShownMemberCardUseCase(repository)())
    }

    @Test
    fun `PrepareMemberCardImage forwards the uri and returns the result`() = runTest {
        val result = PrepareMemberCardImageUseCase(repository)("content://x")

        assertEquals(listOf("content://x"), repository.prepareImageCalls)
        assertEquals(repository.prepareImageResult, result)
    }

    @Test
    fun `PrepareMemberCardImage returns the failure`() = runTest {
        repository.prepareImageResult = Outcome.Failure(MemberCardError.ImageUnreadable)

        assertEquals(
            Outcome.Failure(MemberCardError.ImageUnreadable),
            PrepareMemberCardImageUseCase(repository)("content://x"),
        )
    }

    @Test
    fun `AddMemberCard sends the trimmed name`() = runTest {
        val result = AddMemberCardUseCase(repository)("  Ana  ", image)

        assertEquals(Outcome.Success(MemberCardId("card-1")), result)
        assertEquals(listOf("Ana" to image), repository.addCardCalls)
    }

    @Test
    fun `AddMemberCard rejects invalid names without calling the repository`() = runTest {
        val useCase = AddMemberCardUseCase(repository)

        for (name in listOf("", "   ", "a".repeat(MemberCardRules.MAX_NAME_LENGTH + 1))) {
            assertEquals(Outcome.Failure(MemberCardError.InvalidName), useCase(name, image))
        }
        assertEquals(emptyList(), repository.addCardCalls)
    }

    @Test
    fun `AddMemberCard returns LimitReached from the repository`() = runTest {
        val useCase = AddMemberCardUseCase(repository)
        repeat(MemberCardRules.MAX_CARDS) { useCase("Tarjeta $it", image) }

        assertEquals(Outcome.Failure(MemberCardError.LimitReached), useCase("Another", image))
        assertEquals(MemberCardRules.MAX_CARDS, repository.cards.value.size)
    }

    @Test
    fun `RenameMemberCard sends the trimmed name`() = runTest {
        val card = aMemberCardModel(id = MemberCardId("a"))
        repository.cards.value = listOf(card)

        val result = RenameMemberCardUseCase(repository)(card.id, "  New  ")

        assertEquals(Outcome.Success(Unit), result)
        assertEquals(listOf(card.id to "New"), repository.renameCalls)
        assertEquals("New", repository.cards.value.single().name)
    }

    @Test
    fun `RenameMemberCard rejects invalid names without calling the repository`() = runTest {
        val useCase = RenameMemberCardUseCase(repository)

        for (name in listOf("", " ", "a".repeat(25))) {
            assertEquals(Outcome.Failure(MemberCardError.InvalidName), useCase(MemberCardId("a"), name))
        }
        assertEquals(emptyList(), repository.renameCalls)
    }

    @Test
    fun `RenameMemberCard returns NotFound for a missing card`() = runTest {
        assertEquals(
            Outcome.Failure(MemberCardError.NotFound),
            RenameMemberCardUseCase(repository)(MemberCardId("zzz"), "Name"),
        )
    }

    @Test
    fun `ReplaceMemberCardImage forwards and returns the result`() = runTest {
        val card = aMemberCardModel(id = MemberCardId("a"))
        repository.cards.value = listOf(card)

        val result = ReplaceMemberCardImageUseCase(repository)(card.id, "content://y")

        assertEquals(Outcome.Success(Unit), result)
        assertEquals(listOf(card.id to "content://y"), repository.replaceImageCalls)
    }

    @Test
    fun `ReplaceMemberCardImage returns the failure`() = runTest {
        val card = aMemberCardModel(id = MemberCardId("a"))
        repository.cards.value = listOf(card)
        repository.replaceImageFailure = MemberCardError.StorageFailed

        assertEquals(
            Outcome.Failure(MemberCardError.StorageFailed),
            ReplaceMemberCardImageUseCase(repository)(card.id, "content://y"),
        )
    }

    @Test
    fun `DeleteMemberCard forwards and is idempotent`() = runTest {
        val card = aMemberCardModel(id = MemberCardId("a"))
        repository.cards.value = listOf(card)
        val useCase = DeleteMemberCardUseCase(repository)

        useCase(card.id)
        useCase(card.id)

        assertEquals(listOf(card.id, card.id), repository.deleteCalls)
        assertEquals(emptyList(), repository.cards.value)
    }
}
