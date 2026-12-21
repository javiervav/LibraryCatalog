package com.javiervav.librarycatalog.data.cover

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AbeBooksCoverUrlTest {

    private val marked = "https://static.cegal.es/imagenes/marcadas/"

    @Test
    fun `user example gives the expected URL`() {
        assertEquals(
            "https://pictures.abebooks.com/isbn/9788498140620-us.jpg",
            abeBooksCoverUrl("9788498140620"),
        )
    }

    @Test
    fun `constants`() {
        assertEquals("https://pictures.abebooks.com/isbn/", ABEBOOKS_COVER_PREFIX)
        assertEquals(1_024, ABEBOOKS_MIN_COVER_BYTES)
    }

    @Test
    fun `isbn13 is rebuilt from CEGAL URLs`() {
        assertEquals("9788498140620", isbn13FromCegalCoverUrl("${marked}9788498/978849814062.gif"))
        assertEquals("9788484313106", isbn13FromCegalCoverUrl("${marked}9788484/978848431310.gif"))
        assertEquals("9788496325906", isbn13FromCegalCoverUrl("${marked}9788496/978849632590.gif"))
        // The architect table says ...0, but 0 is not the ISBN-13 check digit of 979138841204 (it is 2).
        assertEquals("9791388412042", isbn13FromCegalCoverUrl("${marked}9791388/979138841204.gif"))
    }

    @Test
    fun `round trip with cegalCoverUrl`() {
        val isbns = listOf(
            "9788496874213", "9788498140651", "9791034301232", "9788432236372",
            "9788498140620", "9788484313106", "9788496325906", "9791388412042",
        )
        for (isbn in isbns) assertEquals(isbn, isbn13FromCegalCoverUrl(cegalCoverUrl(isbn)), isbn)
    }

    @Test
    fun `directory not matching the key is null`() {
        assertNull(isbn13FromCegalCoverUrl("${marked}9788499/978849814062.gif"))
    }

    @Test
    fun `malformed key or suffix is null`() {
        assertNull(isbn13FromCegalCoverUrl("${marked}9788498/9788498140620.gif"))
        assertNull(isbn13FromCegalCoverUrl("${marked}9788498/97884981406X.gif"))
        assertNull(isbn13FromCegalCoverUrl("${marked}9788498/978849814062"))
        assertNull(isbn13FromCegalCoverUrl("${marked}9788498/978849814062.gif?a=1"))
    }

    @Test
    fun `other URLs are null`() {
        assertNull(isbn13FromCegalCoverUrl(redeLocalCoverUrl("1567555")))
        assertNull(isbn13FromCegalCoverUrl("http://static.cegal.es/imagenes/marcadas/9788498/978849814062.gif"))
        assertNull(isbn13FromCegalCoverUrl(""))
    }
}
