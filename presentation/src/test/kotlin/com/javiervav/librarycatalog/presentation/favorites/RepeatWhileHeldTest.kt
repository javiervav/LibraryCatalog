package com.javiervav.librarycatalog.presentation.favorites

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class RepeatWhileHeldTest {

    private val hold = HoldState()
    private val stepTimes = mutableListOf<Long>()
    private var ends = 0

    /** A press held until the returned job is cancelled; [stepsLeft] steps change the order. */
    private fun TestScope.press(stepsLeft: Int = Int.MAX_VALUE): Job = launch {
        repeatWhileHeld(
            hold = hold,
            onRepeat = {
                stepTimes += currentTime
                stepTimes.size <= stepsLeft
            },
            onEnd = { ends++ },
            timeSource = testScheduler.timeSource,
        )
    }

    private fun TestScope.holdFor(millis: Long) {
        advanceTimeBy(millis)
        runCurrent()
    }

    @Test
    fun `a press released before the first repeat does nothing`() = runTest {
        val press = press()

        holdFor(399)
        press.cancel()
        runCurrent()

        assertEquals(emptyList(), stepTimes)
        assertEquals(0, ends)
        assertFalse(hold.ignoreNextClick)
    }

    @Test
    fun `steps repeat slowly at first and faster after one second`() = runTest {
        val press = press()

        holdFor(1_316)
        press.cancel()
        runCurrent()

        assertEquals(listOf(400L, 733L, 1_066L, 1_191L, 1_316L), stepTimes)
    }

    @Test
    fun `releasing a press that repeated ends once and ignores its click`() = runTest {
        val press = press()

        holdFor(800)
        assertEquals(0, ends)
        press.cancel()
        holdFor(1_000)

        assertEquals(2, stepTimes.size)
        assertEquals(1, ends)
        assertTrue(hold.ignoreNextClick)
    }

    @Test
    fun `the repetition stops by itself at the end of the list`() = runTest {
        val press = press(stepsLeft = 1)

        holdFor(5_000)

        assertTrue(press.isCompleted)
        assertEquals(listOf(400L, 733L), stepTimes)
        assertEquals(1, ends)
    }

    @Test
    fun `a first step that changes nothing is not a repetition`() = runTest {
        val press = press(stepsLeft = 0)

        holdFor(5_000)

        assertTrue(press.isCompleted)
        assertEquals(listOf(400L), stepTimes)
        assertEquals(0, ends)
        assertFalse(hold.ignoreNextClick)
    }
}
