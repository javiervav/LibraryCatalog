package com.javiervav.librarycatalog.data.datasource.local

import kotlin.test.Test
import kotlin.test.assertEquals

class MergeOrderTest {
    private val current = listOf("a", "b", "c", "d")

    @Test
    fun `same order is returned unchanged`() {
        assertEquals(current, mergeOrder(current, current))
    }

    @Test
    fun `moving an item up`() {
        assertEquals(listOf("a", "c", "b", "d"), mergeOrder(current, listOf("a", "c", "b", "d")))
    }

    @Test
    fun `moving an item down`() {
        assertEquals(listOf("b", "c", "a", "d"), mergeOrder(current, listOf("b", "c", "a", "d")))
    }

    @Test
    fun `moving an item to the top`() {
        assertEquals(listOf("d", "a", "b", "c"), mergeOrder(current, listOf("d", "a", "b", "c")))
    }

    @Test
    fun `moving an item to the bottom`() {
        assertEquals(listOf("b", "c", "d", "a"), mergeOrder(current, listOf("b", "c", "d", "a")))
    }

    @Test
    fun `unknown id is ignored`() {
        assertEquals(listOf("b", "a", "c", "d"), mergeOrder(current, listOf("b", "x", "a", "c", "d")))
    }

    @Test
    fun `repeated id counts once at its first occurrence`() {
        assertEquals(listOf("b", "a", "c", "d"), mergeOrder(current, listOf("b", "a", "b", "c", "d")))
    }

    @Test
    fun `saved id missing from the request goes on top`() {
        assertEquals(listOf("a", "c", "b", "d"), mergeOrder(current, listOf("c", "b", "d")))
    }

    @Test
    fun `two missing ids go on top in their current order`() {
        assertEquals(listOf("a", "c", "d", "b"), mergeOrder(current, listOf("d", "b")))
    }

    @Test
    fun `unknown, repeated and missing ids in the same request`() {
        assertEquals(listOf("a", "c", "d", "b"), mergeOrder(current, listOf("d", "x", "b", "d")))
    }

    @Test
    fun `empty current returns empty`() {
        assertEquals(emptyList(), mergeOrder(emptyList(), listOf("a", "b")))
    }

    @Test
    fun `empty request keeps the current order`() {
        assertEquals(current, mergeOrder(current, emptyList()))
    }
}
