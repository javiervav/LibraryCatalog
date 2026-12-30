package com.javiervav.librarycatalog.presentation.explore

import com.javiervav.librarycatalog.presentation.common.CoverDefaults

/** System font scale from which the grid has a single column. */
private const val LARGE_FONT_SCALE = 1.3f

/**
 * 1 with a font of 130 % or more, otherwise 2 (design explorar.md, section 3): in two columns the
 * longest names would break inside a word.
 */
internal fun exploreColumns(fontScale: Float): Int =
    if (fontScale >= LARGE_FONT_SCALE - CoverDefaults.FONT_SCALE_EPSILON) 1 else 2
