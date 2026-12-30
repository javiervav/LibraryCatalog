package com.javiervav.librarycatalog.presentation.detail

import kotlin.test.Test
import kotlin.test.assertEquals

class AuthorDisplayNameTest {
    @Test
    fun `surname and name are swapped and the dates removed`() {
        assertEquals("Jeph Loeb", authorDisplayName("Loeb, Jeph (1958- )"))
        assertEquals("Tim Sale", authorDisplayName("Sale, Tim (1956-)"))
    }

    @Test
    fun `a name without dates is swapped`() {
        assertEquals("Salman Rushdie", authorDisplayName("Rushdie, Salman"))
    }

    @Test
    fun `a name without comma is kept`() {
        assertEquals("Moebius", authorDisplayName("Moebius (1938-2012)"))
        assertEquals("Editorial de ejemplo", authorDisplayName("Editorial de ejemplo"))
    }

    @Test
    fun `a name with two commas is kept without the final parenthesis`() {
        val shown = authorDisplayName("King, Martin Luther, Jr. (1929-1968)")

        assertEquals("King, Martin Luther, Jr.", shown)
    }

    @Test
    fun `a comma without text on one side is not swapped`() {
        assertEquals("Loeb,", authorDisplayName("Loeb,"))
    }

    @Test
    fun `a heading that is only a parenthesis is returned as it is`() {
        assertEquals("(1958- )", authorDisplayName("(1958- )"))
    }
}
