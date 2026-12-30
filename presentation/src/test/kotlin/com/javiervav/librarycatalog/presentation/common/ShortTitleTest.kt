package com.javiervav.librarycatalog.presentation.common

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ShortTitleTest {
    @Test
    fun `gives the text after the slash`() {
        assertEquals("Autor", responsibilityOf("Título / Autor"))
    }

    @Test
    fun `is null without a slash`() {
        assertNull(responsibilityOf("Título"))
    }

    @Test
    fun `is null with a trailing slash`() {
        assertNull(responsibilityOf("Título /"))
    }

    @Test
    fun `is null when nothing precedes the slash`() {
        assertNull(responsibilityOf("/ Autor"))
    }

    @Test
    fun `is null when nothing precedes a spaced slash`() {
        assertNull(responsibilityOf(" / Autor"))
    }

    @Test
    fun `keeps everything after the first of two slashes`() {
        assertEquals("Autor A. Dos / Autor B", responsibilityOf("Uno / Autor A. Dos / Autor B"))
    }
}
