package com.javiervav.librarycatalog.data.cover

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FailedCoverUrlsTest {

    @Test
    fun `empty set contains nothing`() {
        assertFalse(FailedCoverUrls().contains("https://static.cegal.es/imagenes/marcadas/a/b.gif"))
    }

    @Test
    fun `added url is contained and others are not`() {
        val failed = FailedCoverUrls()
        failed.add("https://static.cegal.es/imagenes/marcadas/a/b.gif")
        assertTrue(failed.contains("https://static.cegal.es/imagenes/marcadas/a/b.gif"))
        assertFalse(failed.contains("https://static.cegal.es/imagenes/marcadas/a/c.gif"))
    }

    @Test
    fun `adding twice is harmless`() {
        val failed = FailedCoverUrls()
        failed.add("u")
        failed.add("u")
        assertTrue(failed.contains("u"))
    }
}
