package com.javiervav.librarycatalog.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MemberCardRulesTest {
    @Test
    fun `empty name is invalid`() = assertNull(MemberCardRules.normalizeName(""))

    @Test
    fun `blank name is invalid`() = assertNull(MemberCardRules.normalizeName("   \t "))

    @Test
    fun `surrounding spaces are trimmed`() = assertEquals("Ana", MemberCardRules.normalizeName("  Ana  "))

    @Test
    fun `24 characters are accepted`() {
        val name = "a".repeat(24)
        assertEquals(name, MemberCardRules.normalizeName(name))
    }

    @Test
    fun `25 characters are rejected`() = assertNull(MemberCardRules.normalizeName("a".repeat(25)))

    @Test
    fun `length is checked after trimming`() {
        val name = "a".repeat(24)
        assertEquals(name, MemberCardRules.normalizeName("  $name  "))
        assertNull(MemberCardRules.normalizeName(" " + "a".repeat(25)))
    }

    @Test
    fun `inner spaces are kept`() = assertEquals("Mi  tarjeta", MemberCardRules.normalizeName(" Mi  tarjeta "))
}
