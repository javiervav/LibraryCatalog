package com.javiervav.librarycatalog.data.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CopyRulesTest {

    private fun item(
        homeLibrary: String = "A Coruña – Biblioteca Pública $TARGET_LIBRARY_NAME",
        availability: String? = "InStock",
        statusClass: String? = "available",
    ) = ItemDto(homeLibrary, "Sala", "N RUSH qui", availability, statusClass, null, null)

    private fun detail(vararg items: ItemDto) = BookDetailDto(
        biblionumber = "42",
        title = "  Raw title / Author  ",
        authors = listOf("Author, A"),
        rawDate = ", 2020",
        publisher = null,
        isbns = listOf("978-84-322-3637-2"),
        summary = null,
        items = items.toList(),
        hasLocalCoverSlot = false,
        linkedAuthors = emptyList(),
        subjects = emptyList(),
    )

    @Test
    fun `target library is matched by visible name`() {
        assertTrue(item().isFromTargetLibrary())
        assertTrue(item(homeLibrary = TARGET_LIBRARY_NAME).isFromTargetLibrary())
        assertFalse(item(homeLibrary = "Negreira – Biblioteca Pública Municipal de Negreira").isFromTargetLibrary())
    }

    @Test
    fun `copy is available only when InStock and available class`() {
        assertTrue(item().isAvailable())
        assertFalse(item(availability = "OutOfStock", statusClass = "checkedout").isAvailable())
        assertFalse(item(availability = "OutOfStock").isAvailable())
        assertFalse(item(statusClass = "checkedout").isAvailable())
        assertFalse(item(availability = null).isAvailable())
        assertFalse(item(statusClass = null).isAvailable())
    }

    @Test
    fun `toSearchResultDto copies the fields and keeps the title raw`() {
        val result = detail(item()).toSearchResultDto()

        assertEquals(
            SearchResultDto("42", "  Raw title / Author  ", listOf("Author, A"), ", 2020", true, listOf("978-84-322-3637-2"), false),
            result,
        )
    }

    @Test
    fun `available only counts copies of the target library`() {
        val other = item(homeLibrary = "Negreira")
        assertFalse(detail(other).toSearchResultDto().availableAtTargetLibrary)
        assertFalse(detail().toSearchResultDto().availableAtTargetLibrary)
        assertFalse(detail(item(availability = "OutOfStock", statusClass = "checkedout"), other)
            .toSearchResultDto().availableAtTargetLibrary)
        assertTrue(detail(item(availability = "OutOfStock", statusClass = "checkedout"), item())
            .toSearchResultDto().availableAtTargetLibrary)
    }
}
