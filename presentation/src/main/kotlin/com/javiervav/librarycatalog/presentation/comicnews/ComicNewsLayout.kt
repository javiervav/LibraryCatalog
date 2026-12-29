package com.javiervav.librarycatalog.presentation.comicnews

import com.javiervav.librarycatalog.presentation.common.CoverDefaults

/** Distance from the last book at which the next page is requested (ADR-014). */
private const val LOAD_MORE_DISTANCE = 5

/** The full-width header goes before the books in the grid. */
private const val HEADER_ITEMS = 1

/** System font scale from which the grid has one column less. */
private const val LARGE_FONT_SCALE = 1.3f

/**
 * 3 columns at any width, or 2 with a font of 130 % or more (design novedades-comic.md, state 11).
 */
internal fun comicNewsColumns(fontScale: Float): Int =
    if (fontScale >= LARGE_FONT_SCALE - CoverDefaults.FONT_SCALE_EPSILON) 2 else 3

/**
 * Whether 5 books or fewer are left below [lastVisibleItemIndex], an index of the grid (header
 * included; the footer comes after the books). False before the grid is laid out.
 */
internal fun isNearComicNewsEnd(lastVisibleItemIndex: Int?, bookCount: Int): Boolean =
    lastVisibleItemIndex != null &&
        bookCount - 1 - (lastVisibleItemIndex - HEADER_ITEMS) <= LOAD_MORE_DISTANCE
