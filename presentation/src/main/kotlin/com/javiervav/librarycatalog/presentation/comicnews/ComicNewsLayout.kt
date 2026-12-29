package com.javiervav.librarycatalog.presentation.comicnews

import androidx.compose.ui.unit.Dp
import com.javiervav.librarycatalog.presentation.detail.shouldStackDetailHeader

/** Distance from the last book at which the next page is requested (ADR-014). */
private const val LOAD_MORE_DISTANCE = 5

/** The full-width header goes before the books in the grid. */
private const val HEADER_ITEMS = 1

/**
 * 3 columns, or 2 with a large font or a narrow window (design novedades-comic.md, state 11).
 * Same thresholds as the detail header.
 */
internal fun comicNewsColumns(widthDp: Dp, fontScale: Float): Int =
    if (shouldStackDetailHeader(widthDp, fontScale)) 2 else 3

/**
 * Whether 5 books or fewer are left below [lastVisibleItemIndex], an index of the grid (header
 * included; the footer comes after the books). False before the grid is laid out.
 */
internal fun isNearComicNewsEnd(lastVisibleItemIndex: Int?, bookCount: Int): Boolean =
    lastVisibleItemIndex != null &&
        bookCount - 1 - (lastVisibleItemIndex - HEADER_ITEMS) <= LOAD_MORE_DISTANCE
