package com.javiervav.librarycatalog.domain.repository

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.MemberCardError
import com.javiervav.librarycatalog.domain.model.MemberCardId
import com.javiervav.librarycatalog.domain.model.MemberCardRules
import com.javiervav.librarycatalog.domain.model.PreparedImageModel
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FakeMemberCardRepositoryTest {
    private val repository = FakeMemberCardRepository()
    private val image = PreparedImageModel("/prepared/a")

    @Test
    fun `cards are kept in order of addition with sequential ids`() = runTest {
        repository.addCard("B", image)
        repository.addCard("A", image)

        assertEquals(listOf(MemberCardId("card-1"), MemberCardId("card-2")), repository.cards.value.map { it.id })
        assertEquals(listOf("B", "A"), repository.cards.value.map { it.name })
    }

    @Test
    fun `the sixth card is rejected and nothing is saved`() = runTest {
        repeat(MemberCardRules.MAX_CARDS) { repository.addCard("Card $it", image) }

        val result = repository.addCard("Extra", image)

        assertEquals(Outcome.Failure(MemberCardError.LimitReached), result)
        assertEquals(MemberCardRules.MAX_CARDS, repository.cards.value.size)
    }

    @Test
    fun `last shown is null when unset, unknown or deleted`() = runTest {
        assertNull(repository.getLastShownCardId())
        repository.setLastShownCard(MemberCardId("nope"))
        assertNull(repository.getLastShownCardId())

        val id = (repository.addCard("A", image) as Outcome.Success).value
        repository.setLastShownCard(id)
        assertEquals(id, repository.getLastShownCardId())

        repository.deleteCard(id)
        assertNull(repository.getLastShownCardId())
    }
}
