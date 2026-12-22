package com.javiervav.librarycatalog.data.cover

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CegalCoverUrlTest {

    @Test
    fun `user example gives the expected URL`() {
        assertEquals(
            "https://static.cegal.es/imagenes/marcadas/9788496/978849687421.gif",
            cegalCoverUrl("9788496874213"),
        )
    }

    @Test
    fun `key has the first 12 digits and no check digit`() {
        val url = cegalCoverUrl("9788498140651")

        assertEquals("https://static.cegal.es/imagenes/marcadas/9788498/978849814065.gif", url)
        assertTrue(url.endsWith("/978849814065.gif"))
    }

    @Test
    fun `979 prefix is kept`() {
        assertEquals(
            "https://static.cegal.es/imagenes/marcadas/9791034/979103430123.gif",
            cegalCoverUrl("9791034301232"),
        )
    }

    @Test
    fun `URL starts with the allowed prefix`() {
        assertTrue(cegalCoverUrl("9788432236372").startsWith(CEGAL_COVER_PREFIX))
    }
}
