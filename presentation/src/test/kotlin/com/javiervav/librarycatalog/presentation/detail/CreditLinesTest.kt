package com.javiervav.librarycatalog.presentation.detail

import kotlin.test.Test
import kotlin.test.assertEquals

class CreditLinesTest {
    @Test
    fun `role before the name`() {
        assertEquals(
            listOf("Guion: Séverine Vidal"),
            creditLinesOf("T / guion, Séverine Vidal"),
        )
    }

    @Test
    fun `capitalized single word role`() {
        assertEquals(
            listOf("Guion: Séverine Vidal"),
            creditLinesOf("T / Guion, Séverine Vidal"),
        )
    }

    @Test
    fun `role after the name`() {
        assertEquals(
            listOf("Guión: Frank Miller"),
            creditLinesOf("T / Frank Miller, guión"),
        )
    }

    @Test
    fun `role after a list of names`() {
        assertEquals(
            listOf("Guión: Jeph Loeb, Tim Sale"),
            creditLinesOf("T / Jeph Loeb, Tim Sale, guión"),
        )
    }

    @Test
    fun `role before a list of names`() {
        assertEquals(
            listOf("Guion: Jeph Loeb, Tim Sale"),
            creditLinesOf("T / guion, Jeph Loeb, Tim Sale"),
        )
    }

    @Test
    fun `list of names stays`() {
        assertEquals(
            listOf("Jeph Loeb, Tim Sale"),
            creditLinesOf("T / Jeph Loeb, Tim Sale"),
        )
    }

    @Test
    fun `one line per semicolon part without the closing period`() {
        assertEquals(
            listOf("Salman Rushdie", "Traducción del inglés por Javier Calvo"),
            creditLinesOf("T / Salman Rushdie ; traducción del inglés por Javier Calvo."),
        )
    }

    @Test
    fun `et al stays`() {
        assertEquals(
            listOf("Jeph Loeb ... [et al.]"),
            creditLinesOf("T / Jeph Loeb ... [et al.]"),
        )
    }

    @Test
    fun `list of names with et al stays`() {
        assertEquals(
            listOf("Jeph Loeb, Tim Sale ... [et al.]"),
            creditLinesOf("T / Jeph Loeb, Tim Sale ... [et al.]"),
        )
    }

    @Test
    fun `Jr keeps its period`() {
        assertEquals(
            listOf("Robert Downey Jr."),
            creditLinesOf("T / Robert Downey Jr."),
        )
    }

    @Test
    fun `initials keep their period`() {
        assertEquals(
            listOf("Guion: J.M."),
            creditLinesOf("T / guion, J.M."),
        )
    }

    @Test
    fun `no slash gives no lines`() {
        assertEquals(
            emptyList<String>(),
            creditLinesOf("Título"),
        )
    }

    @Test
    fun `trailing slash gives no lines`() {
        assertEquals(
            emptyList<String>(),
            creditLinesOf("Título /"),
        )
    }

    @Test
    fun `only a semicolon after the slash gives no lines`() {
        assertEquals(
            emptyList<String>(),
            creditLinesOf("Título / ;"),
        )
    }

    @Test
    fun `known limit, single word first name is taken as a role`() {
        assertEquals(
            listOf("Hergé: Bob de Moor"),
            creditLinesOf("T / Hergé, Bob de Moor"),
        )
    }
}
