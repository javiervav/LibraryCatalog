package com.javiervav.librarycatalog.presentation.membercards

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MemberCardNameRulesTest {
    @Test
    fun `empty name is not valid`() = assertFalse(isValidCardName(""))

    @Test
    fun `blank name is not valid`() = assertFalse(isValidCardName("   "))

    @Test
    fun `one character is valid`() = assertTrue(isValidCardName("a"))

    @Test
    fun `24 characters are valid`() = assertTrue(isValidCardName("a".repeat(24)))

    @Test
    fun `25 characters are not valid`() = assertFalse(isValidCardName("a".repeat(25)))

    @Test
    fun `surrounding spaces are trimmed before counting`() {
        assertTrue(isValidCardName(" " + "a".repeat(24) + " "))
        assertFalse(isValidCardName(" " + "a".repeat(25) + " "))
    }

    @Test
    fun `emojis count as UTF-16 units like the domain`() {
        // Each emoji is two UTF-16 units: 12 fit in 24, 13 do not.
        assertTrue(isValidCardName("😀".repeat(12)))
        assertFalse(isValidCardName("😀".repeat(13)))
    }
}
