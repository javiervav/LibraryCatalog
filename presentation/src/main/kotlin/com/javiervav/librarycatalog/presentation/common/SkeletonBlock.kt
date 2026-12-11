package com.javiervav.librarycatalog.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.javiervav.librarycatalog.presentation.search.skeletonColor
import com.javiervav.librarycatalog.presentation.search.skeletonHighlightColor

/**
 * Skeleton block with the same tone and shimmer as the search skeleton bars, but sized by the
 * caller's [modifier] (a bar is sized by a width fraction and a height). [progress] comes from
 * `rememberShimmerProgress()`.
 */
@Composable
internal fun SkeletonBlock(
    progress: State<Float>,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 8.dp,
) {
    val base = skeletonColor()
    val highlight = skeletonHighlightColor()
    Box(
        modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(base)
            .drawBehind {
                val start = -size.width + progress.value * 2f * size.width
                drawRect(
                    Brush.horizontalGradient(
                        colors = listOf(base, highlight, base),
                        startX = start,
                        endX = start + size.width,
                    ),
                )
            },
    )
}
