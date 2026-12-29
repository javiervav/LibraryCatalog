package com.javiervav.librarycatalog.presentation.common

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Every cover measure lives ONLY here (design portadas.md; ui-models.md, 5f.1), so that a value
 * confirmed in the user's device test is a one-line change.
 */
internal object CoverDefaults {
    /** List box, 3:4 (design 3.2, option A). */
    val ListWidth: Dp = 72.dp
    val ListHeight: Dp = 96.dp

    /** Box to text column in the result card. */
    val ListGap: Dp = 12.dp

    /** Favorites row box, 3:4 (ADR-059). */
    val FavoriteWidth: Dp = 48.dp
    val FavoriteHeight: Dp = 64.dp

    /** Between the elements of a favorite row, cover included (ui-models.md, 5c.13). */
    val FavoriteGap: Dp = 8.dp

    /** Detail box, 3:4 (design 4.1). */
    val DetailWidth: Dp = 90.dp
    val DetailHeight: Dp = 120.dp

    /** Box to title/authors/year in the detail header (side by side and stacked). */
    val DetailGap: Dp = 16.dp

    /** TO CONFIRM in the user's test (0.dp if the watermark looks clipped). */
    val CornerRadius: Dp = 4.dp

    /** `outlineVariant`, image state only. */
    val BorderWidth: Dp = 1.dp

    /** 45 % of 72 dp. */
    val ListPlaceholderIcon: Dp = 32.dp

    /** 45 % of 90 dp. */
    val DetailPlaceholderIcon: Dp = 40.dp

    /** 50 % of 48 dp (mockup). */
    val FavoritePlaceholderIcon: Dp = 24.dp

    /** Comic news box: fills its grid column in 3:4 up to this width (ADR-064). */
    val NewsMaxWidth: Dp = 160.dp
    const val NEWS_ASPECT_RATIO: Float = 3f / 4f

    /** "Nuevo" label to the top and start edges of the comic news box. */
    val NewsBadgeInset: Dp = 4.dp

    /** About 45 % of the 104 dp box of a 360 dp wide screen. */
    val NewsPlaceholderIcon: Dp = 48.dp

    const val FADE_MILLIS: Int = 150

    /** TO CONFIRM: stack the detail header if the window width is below this. */
    val DetailStackBelowWidth: Dp = 340.dp

    /** TO CONFIRM: stack the detail header if the font scale is at least this. */
    const val DETAIL_STACK_FONT_SCALE: Float = 1.3f

    /** Float tolerance for the font scale comparison above. */
    const val FONT_SCALE_EPSILON: Float = 0.01f

    /** Cap of the enlarged image (4x the detail box; design portada-ampliada.md, section 3). */
    val EnlargedMaxWidth: Dp = 360.dp
    val EnlargedMaxHeight: Dp = 480.dp

    /** Around the enlarged image, inside the safe drawing area. */
    val EnlargedMargin: Dp = 16.dp

    const val ENLARGED_FADE_MILLIS: Int = 200
}
