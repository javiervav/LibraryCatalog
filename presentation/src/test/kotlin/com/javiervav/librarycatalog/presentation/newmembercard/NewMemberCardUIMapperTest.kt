package com.javiervav.librarycatalog.presentation.newmembercard

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NewMemberCardUIMapperTest {
    private fun free(vararg names: String) = firstFreeCardNumber(names.toList()) { "Tarjeta $it" }

    @Test
    fun `no cards gives 1`() = assertEquals(1, free())

    @Test
    fun `Tarjeta 1 and Tarjeta 3 give 2`() = assertEquals(2, free("Tarjeta 1", "Tarjeta 3"))

    @Test
    fun `Tarjeta 1 and Tarjeta 2 give 3`() = assertEquals(3, free("Tarjeta 2", "Tarjeta 1"))

    @Test
    fun `names that do not follow the format do not count`() =
        assertEquals(1, free("Mi tarjeta", "Hijo", "tarjeta 1", "Tarjeta"))

    @Test
    fun `a name with a trailing space does not count`() = assertEquals(1, free("Tarjeta 1 "))

    @Test
    fun `repeated names count once`() = assertEquals(2, free("Tarjeta 1", "Tarjeta 1"))

    private val ready = NewMemberCardUIState(image = NewMemberCardImageUIModel.Ready("/p"))

    @Test
    fun `save is enabled with a ready image and a valid name`() = assertTrue(ready.canSave("Hijo"))

    @Test
    fun `save is enabled with a name of exactly 24 characters`() = assertTrue(ready.canSave("a".repeat(24)))

    @Test
    fun `save is enabled when the name has 24 characters plus surrounding spaces`() =
        assertTrue(ready.canSave("  " + "a".repeat(24) + " "))

    @Test
    fun `save is disabled with a name of 25 characters`() = assertFalse(ready.canSave("a".repeat(25)))

    @Test
    fun `save is disabled with an empty or blank name`() {
        assertFalse(ready.canSave(""))
        assertFalse(ready.canSave("   "))
    }

    @Test
    fun `save is disabled while preparing or unreadable`() {
        assertFalse(NewMemberCardUIState(image = NewMemberCardImageUIModel.Preparing).canSave("Hijo"))
        assertFalse(NewMemberCardUIState(image = NewMemberCardImageUIModel.Unreadable).canSave("Hijo"))
    }

    @Test
    fun `save is disabled while saving or after saving`() {
        assertFalse(ready.copy(isSaving = true).canSave("Hijo"))
        assertFalse(ready.copy(isSaved = true).canSave("Hijo"))
    }
}
