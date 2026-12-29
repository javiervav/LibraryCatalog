package com.javiervav.librarycatalog.data.datasource.local

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class FakeComicNewsLocalDataSourceTest {

    private val source = FakeComicNewsLocalDataSource()

    @Test
    fun `starts without check, total or unseen`() = runTest {
        assertNull(source.lastCheckDay())
        assertNull(source.observeLastTotal().first())
        assertTrue(source.observeUnseenIds().first().isEmpty())
    }

    @Test
    fun `the first check is the baseline and everything is seen`() = runTest {
        source.recordCheck(listOf("1", "2"), day = 10)

        assertTrue(source.state.baselineDone)
        assertTrue(source.unseenIds().isEmpty())
        assertEquals(10L, source.lastCheckDay())
        assertEquals(2, source.observeLastTotal().first())
    }

    @Test
    fun `with a baseline only unknown ids are unseen and none is removed`() = runTest {
        source.recordCheck(listOf("1", "2"), day = 10)

        source.recordCheck(listOf("2", "3"), day = 11)

        assertEquals(setOf("3"), source.observeUnseenIds().first())
        assertEquals(setOf("1", "2", "3"), source.comics.keys)
        assertEquals(2, source.observeLastTotal().first())
    }

    @Test
    fun `an unseen comic stays unseen in the next check`() = runTest {
        source.recordCheck(listOf("1"), day = 10)
        source.recordCheck(listOf("1", "2"), day = 11)

        source.recordCheck(listOf("1", "2"), day = 12)

        assertEquals(setOf("2"), source.unseenIds())
    }

    @Test
    fun `an empty check saves day and total without creating a baseline`() = runTest {
        source.recordCheck(emptyList(), day = 10)

        assertFalse(source.state.baselineDone)
        assertEquals(10L, source.lastCheckDay())
        assertEquals(0, source.observeLastTotal().first())
    }

    @Test
    fun `an empty check keeps the baseline and the known ids`() = runTest {
        source.recordCheck(listOf("1"), day = 10)

        source.recordCheck(emptyList(), day = 11)

        assertTrue(source.state.baselineDone)
        assertEquals(mapOf("1" to true), source.comics)
    }

    @Test
    fun `a failed check clears the total and saves the day only if given`() = runTest {
        source.recordCheck(listOf("1"), day = 10)

        source.recordFailedCheck(day = null)
        assertEquals(10L, source.lastCheckDay())
        assertNull(source.observeLastTotal().first())

        source.recordFailedCheck(day = 11)
        assertEquals(11L, source.lastCheckDay())
        assertTrue(source.state.baselineDone)
    }

    @Test
    fun `a page without baseline writes nothing`() = runTest {
        assertTrue(source.recordPage(listOf("1")).isEmpty())

        assertTrue(source.comics.isEmpty())
    }

    @Test
    fun `a page stores unknown ids as unseen and returns the unseen among its ids`() = runTest {
        source.recordCheck(listOf("1"), day = 10)
        source.recordCheck(listOf("1", "2"), day = 11)

        val unseen = source.recordPage(listOf("1", "3"))

        assertEquals(setOf("3"), unseen)
        assertEquals(setOf("2", "3"), source.unseenIds())
    }

    @Test
    fun `markSeen marks only the given known ids`() = runTest {
        source.recordCheck(listOf("1"), day = 10)
        source.recordCheck(listOf("1", "2", "3"), day = 11)

        source.markSeen(setOf("2", "unknown"))

        assertEquals(setOf("3"), source.unseenIds())
        assertEquals(setOf("1", "2", "3"), source.comics.keys)
    }
}
