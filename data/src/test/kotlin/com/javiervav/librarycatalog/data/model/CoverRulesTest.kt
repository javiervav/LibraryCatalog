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
        assertNull(normalizeCoverIsbn("9778496874214"))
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
        assertEquals("9788496874213", coverIsbnFrom(listOf("9788496874213")))
    }

    @Test
    fun `coverIsbnFrom enabled normalises and disabled gives null`() {
        assertEquals("9788484311515", coverIsbnFrom(listOf("84-8431-151-1"), enabled = true))
        assertNull(coverIsbnFrom(listOf("84-8431-151-1"), enabled = false))
        assertNull(coverIsbnFrom(listOf("9788496874213"), enabled = false))
        assertNull(coverIsbnFrom(listOf("not an isbn"), enabled = true))
        assertNull(coverIsbnFrom(emptyList(), enabled = true))
    }

    @Test
    fun `coverIsbnFrom takes the first valid value in list order`() {
        assertEquals("9788484311515", coverIsbnFrom(listOf("1130-9091", "84-8914-219-9", "84-8431-151-1", "9788496874213")))
        assertEquals("9788496874213", coverIsbnFrom(listOf("9788496874213", "84-8431-151-1")))
        assertEquals("9788484313106", coverIsbnFrom(listOf("84-8431-310-7 (v. 1)")))
    }

    @Test
    fun `firstIsbnCandidate keeps the leading run of digits, hyphens and X`() {
        assertEquals("84-8431-310-7", firstIsbnCandidate("84-8431-310-7 (v. 1)"))
        assertEquals("978-84-15628-07-1", firstIsbnCandidate("978-84-15628-07-1."))
        assertEquals("84-8431-474-X", firstIsbnCandidate("  84-8431-474-X  "))
        assertEquals("84-9814-218-0", firstIsbnCandidate("84-9814-218-0 (v.2)"))
        assertEquals("9788496874213", firstIsbnCandidate("9788496874213"))
        assertEquals("84-9814-065-x", firstIsbnCandidate("84-9814-065-x"))
        assertNull(firstIsbnCandidate("(v. 1) 84-8431-310-7"))
        assertNull(firstIsbnCandidate(""))
        assertNull(firstIsbnCandidate("   "))
        assertNull(firstIsbnCandidate("ISBN 84-8431-310-7"))
    }

    @Test
    fun `candidate with a leading non-ISBN run is not valid`() {
        assertNull(coverIsbnFrom(listOf("(v. 1) 84-8431-310-7")))
        assertEquals("9788484314745", coverIsbnFrom(listOf("84-8431-474-X")))
        assertEquals("9788460927129", coverIsbnFrom(listOf("84-609-2712-1")))
    }

    @Test
    fun `localCoverIdFor gives the biblionumber only without ISBN, with slot and ASCII digits`() {
        assertEquals("1567555", localCoverIdFor(null, true, "1567555"))
        assertNull(localCoverIdFor("9788415628071", true, "1567555"))
        assertNull(localCoverIdFor(null, false, "1567555"))
        assertNull(localCoverIdFor(null, true, ""))
        assertNull(localCoverIdFor(null, true, "15675a5"))
        assertNull(localCoverIdFor(null, true, "1567555 "))
        assertNull(localCoverIdFor(null, true, "\uFF11\uFF15\uFF16"))
        assertNull(localCoverIdFor(null, true, "1567555", enabled = false))
    }

    @Test
    fun `storedFavoriteCoverKey normalizes the ISBN and keeps the slot only without ISBN`() {
        assertEquals("9788484311515" to null, storedFavoriteCoverKey("8484311511", null, "42"))
        assertEquals("9788484311515" to null, storedFavoriteCoverKey("9788484311515", "42", "42"))
        assertEquals(null to "42", storedFavoriteCoverKey(null, "42", "42"))
        assertEquals(null to "42", storedFavoriteCoverKey("9788484311516", "42", "42"))
        assertEquals(null to null, storedFavoriteCoverKey("9788484311516", null, "42"))
    }

    @Test
    fun `storedFavoriteCoverKey drops a local id that is not the biblionumber or not ASCII digits`() {
        assertEquals(null to null, storedFavoriteCoverKey(null, "41", "42"))
        assertEquals(null to null, storedFavoriteCoverKey(null, null, "42"))
        assertEquals(null to null, storedFavoriteCoverKey(null, "4a", "4a"))
        assertEquals(null to null, storedFavoriteCoverKey(null, "", ""))
    }

    @Test
    fun `storedFavoriteCoverKey follows the switches`() {
        assertEquals(null to null, storedFavoriteCoverKey("9788484311515", null, "42", coversEnabled = false))
        assertEquals(null to null, storedFavoriteCoverKey(null, "42", "42", coversEnabled = false))
        assertEquals(null to null, storedFavoriteCoverKey(null, "42", "42", localCoversEnabled = false))
        assertEquals(
            "9788484311515" to null,
            storedFavoriteCoverKey("9788484311515", null, "42", localCoversEnabled = false),
        )
    }
}
