package com.javiervav.librarycatalog.data.datasource.local

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class FakeMemberCardsLocalDataSourceTest {

    private val source = FakeMemberCardsLocalDataSource()

    @Test
    fun insertsInOrderOfAdditionAndStopsAtTheLimit() = runTest {
        repeat(3) { assertTrue(source.insertIfBelowLimit("id$it", "n$it", "f$it", maxCards = 3)) }

        assertFalse(source.insertIfBelowLimit("extra", "n", "f", maxCards = 3))

        assertEquals(listOf("id0", "id1", "id2"), source.stored.map { it.id })
        assertEquals(listOf(1L, 2L, 3L), source.stored.map { it.position })
    }

    @Test
    fun renameReportsWhetherTheCardExists() = runTest {
        source.insertIfBelowLimit("a", "old", "f", maxCards = 5)

        assertTrue(source.rename("a", "new"))
        assertFalse(source.rename("missing", "new"))
        assertEquals("new", source.stored.single().name)
    }

    @Test
    fun replaceImageFileReturnsThePreviousNameOrNull() = runTest {
        source.insertIfBelowLimit("a", "n", "old", maxCards = 5)

        assertEquals("old", source.replaceImageFile("a", "new"))
        assertNull(source.replaceImageFile("missing", "x"))
        assertEquals(setOf("new"), source.imageFiles())
    }

    @Test
    fun deleteReturnsTheFileNameAndIsIdempotent() = runTest {
        source.insertIfBelowLimit("a", "n", "f", maxCards = 5)

        assertEquals("f", source.delete("a"))
        assertNull(source.delete("a"))
        assertTrue(source.stored.isEmpty())
    }

    @Test
    fun lastShownIsNullWhenTheCardIsGone() = runTest {
        source.insertIfBelowLimit("a", "n", "f", maxCards = 5)
        assertNull(source.lastShownId())

        source.setLastShownId("a")
        assertEquals("a", source.lastShownId())

        source.delete("a")
        assertNull(source.lastShownId())
    }
}
