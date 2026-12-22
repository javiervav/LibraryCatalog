package com.javiervav.librarycatalog.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import com.javiervav.librarycatalog.presentation.common.CoverDefaults

/**
 * True if the detail header must be stacked (cover above the text) instead of side by side:
 * the window is narrower than [CoverDefaults.DetailStackBelowWidth] or the system font scale
 * is at least [CoverDefaults.DETAIL_STACK_FONT_SCALE] (design portadas.md, 4.2).
 */
internal fun shouldStackDetailHeader(widthDp: Dp, fontScale: Float): Boolean =
    widthDp < CoverDefaults.DetailStackBelowWidth ||
        fontScale >= CoverDefaults.DETAIL_STACK_FONT_SCALE - CoverDefaults.FONT_SCALE_EPSILON

/**
 * Shared layout of the real header and of its skeleton, so the skeleton does not jump when the
 * data arrives: [cover] and [text] side by side, or stacked with the text at full width.
 * The window width and the font scale are read from composition locals, so a rotation or a
 * font change recompute it by themselves.
 */
@Composable
internal fun DetailHeaderLayout(
    cover: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    text: @Composable ColumnScope.() -> Unit,
) {
    val density = LocalDensity.current
    val windowWidth = with(density) { LocalWindowInfo.current.containerSize.width.toDp() }
    if (shouldStackDetailHeader(windowWidth, density.fontScale)) {
        Column(modifier = modifier.fillMaxWidth()) {
            cover()
            Spacer(Modifier.height(CoverDefaults.DetailGap))
            Column(modifier = Modifier.fillMaxWidth(), content = text)
        }
    } else {
        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.Start,
        ) {
            cover()
            Spacer(Modifier.width(CoverDefaults.DetailGap))
            Column(modifier = Modifier.weight(1f), content = text)
        }
    }
}
