package com.javiervav.librarycatalog.data.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CoverRulesTest {

    @Test
    fun `valid ISBN-10 becomes ISBN-13 with recomputed check digit`() {
        assertEquals("9788484311515", normalizeCoverIsbn("8484311511"))
    }

    @Test
    fun `ISBN-10 with X check digit from the saved page normalises`() {
        assertEquals("9788498140651", normalizeCoverIsbn("849814065X"))
        assertEquals("9788498140651", normalizeCoverIsbn("849814065x"))
    }

    @Test
    fun `valid ISBN-13 is kept`() {
        assertEquals("9788496874213", normalizeCoverIsbn("9788496874213"))
        assertEquals("9788432236372", normalizeCoverIsbn("9788432236372"))
    }

    @Test
    fun `979 prefix is accepted when valid`() {
        assertEquals("9791034301232", normalizeCoverIsbn("9791034301232"))
        assertNull(normalizeCoverIsbn("9791034301233"))
    }

    @Test
    fun `wrong check digit discards the ISBN`() {
        assertNull(normalizeCoverIsbn("84-8914-219-9"))
        assertNull(normalizeCoverIsbn("9788496874214"))
        assertNull(normalizeCoverIsbn("8484311512"))
    }

    @Test
    fun `ISBN-13 without 978 or 979 prefix is rejected even with a valid check digit`() {
        assertNull(normalizeCoverIsbn("9778496874219"))
    }

    @Test
    fun `hyphens and spaces are ignored`() {
        assertEquals("9788496874213", normalizeCoverIsbn(" 9788496874213 "))
        assertEquals("9788496874213", normalizeCoverIsbn("978-84-96874-21-3"))
        assertEquals("9788484311515", normalizeCoverIsbn("84 84311 51 1"))
    }

    @Test
    fun `null blank ISSN letters and other lengths give null`() {
        assertNull(normalizeCoverIsbn(null))
        assertNull(normalizeCoverIsbn(""))
        assertNull(normalizeCoverIsbn("   "))
        assertNull(normalizeCoverIsbn("1130-9091"))
        assertNull(normalizeCoverIsbn("978849687421X"))
        assertNull(normalizeCoverIsbn("abcdefghij"))
        assertNull(normalizeCoverIsbn("84843115"))
        assertNull(normalizeCoverIsbn("97884968742133"))
        assertNull(normalizeCoverIsbn("X484311511"))
    }

    @Test
    fun `covers are enabled by default`() {
        assertEquals(true, COVERS_ENABLED)
        assertEquals("9788496874213", coverIsbnFor("9788496874213"))
    }

    @Test
    fun `coverIsbnFor enabled normalises and disabled gives null`() {
        assertEquals("9788484311515", coverIsbnFor("8484311511", enabled = true))
        assertNull(coverIsbnFor("8484311511", enabled = false))
        assertNull(coverIsbnFor("9788496874213", enabled = false))
        assertNull(coverIsbnFor("not an isbn", enabled = true))
        assertNull(coverIsbnFor(null, enabled = true))
    }
}
