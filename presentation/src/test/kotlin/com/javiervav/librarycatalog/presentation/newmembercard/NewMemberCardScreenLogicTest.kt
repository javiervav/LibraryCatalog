package com.javiervav.librarycatalog.presentation.newmembercard

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NewMemberCardScreenLogicTest {
    private val format = { n: Int -> "Tarjeta $n" }

    @Test
    fun `default name waits for the names of the saved cards`() {
        assertNull(defaultNameToApply(null, alreadyApplied = false, currentText = "", format = format))
    }

    @Test
    fun `default name is the first free number`() {
        val name = defaultNameToApply(listOf("Tarjeta 1", "Tarjeta 3"), false, "", format)
        assertEquals("Tarjeta 2", name)
    }

    @Test
    fun `default name without cards is Tarjeta 1`() {
        assertEquals("Tarjeta 1", defaultNameToApply(emptyList(), false, "", format))
    }

    @Test
    fun `default name is not applied twice`() {
        assertNull(defaultNameToApply(listOf("Tarjeta 1"), alreadyApplied = true, currentText = "", format = format))
    }

    @Test
    fun `default name does not overwrite what the person typed`() {
        assertNull(defaultNameToApply(emptyList(), false, "Hijo", format))
    }

    @Test
    fun `saved is notified once`() {
        assertTrue(shouldNotifySaved(isSaved = true, alreadyNotified = false))
        assertFalse(shouldNotifySaved(isSaved = true, alreadyNotified = true))
        assertFalse(shouldNotifySaved(isSaved = false, alreadyNotified = false))
    }
}
