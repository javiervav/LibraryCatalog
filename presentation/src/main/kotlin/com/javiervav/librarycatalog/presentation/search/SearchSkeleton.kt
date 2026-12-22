package com.javiervav.librarycatalog.presentation.search

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.common.CoverDefaults
import com.javiervav.librarycatalog.presentation.common.SkeletonBlock
import com.javiervav.librarycatalog.presentation.common.rememberAnimationsEnabled

private const val SKELETON_CARDS = 5
private const val SHIMMER_MILLIS = 1400

// Bar widths (title, author, availability) per phantom card, from the mockup (state 2).
private val skeletonWidths = listOf(
    Triple(0.78f, 0.46f, 0.28f),
    Triple(0.90f, 0.38f, 0.30f),
    Triple(0.64f, 0.52f, 0.28f),
    Triple(0.84f, 0.42f, 0.30f),
    Triple(0.70f, 0.48f, 0.28f),
)

/**
 * Design state 2: five phantom cards with a soft shimmer. Hidden from screen readers, which
 * hear "Buscando…" instead (polite live region). No shimmer if system animations are off.
 */
@Composable
internal fun SearchSkeleton(modifier: Modifier = Modifier) {
    val announcement = stringResource(R.string.search_loading_announcement)
    val progress = rememberShimmerProgress()
    Box(modifier = modifier.fillMaxWidth()) {
        Box(
            Modifier
                .size(1.dp)
                .semantics {
                    liveRegion = LiveRegionMode.Polite
                    contentDescription = announcement
                },
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp)
                .clearAndSetSemantics { },
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            repeat(SKELETON_CARDS) { index ->
                val (title, author, availability) = skeletonWidths[index]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(16.dp),
                ) {
                    SkeletonBlock(
                        progress = progress,
                        modifier = Modifier.size(CoverDefaults.ListWidth, CoverDefaults.ListHeight),
                        cornerRadius = CoverDefaults.CornerRadius,
                    )
                    Spacer(Modifier.width(CoverDefaults.ListGap))
                    Column(modifier = Modifier.weight(1f)) {
                        SkeletonBar(title, 16.dp, progress)
                        Box(Modifier.height(12.dp))
                        SkeletonBar(author, 14.dp, progress)
                        Box(Modifier.height(14.dp))
                        SkeletonBar(availability, 16.dp, progress)
                    }
                }
            }
        }
    }
}

@Composable
internal fun SkeletonBar(widthFraction: Float, height: Dp, progress: State<Float>) {
    val base = skeletonColor()
    val highlight = skeletonHighlightColor()
    Box(
        Modifier
            .fillMaxWidth(widthFraction)
            .height(height)
            .clip(RoundedCornerShape(8.dp))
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

/** Shimmer position, 0 to 1, looping; fixed at 0 (no highlight on screen) with animations off. */
@Composable
internal fun rememberShimmerProgress(): State<Float> {
    val animationsEnabled = rememberAnimationsEnabled()
    if (!animationsEnabled) {
        return remember { mutableFloatStateOf(0f) }
    }
    val transition = rememberInfiniteTransition(label = "skeleton")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(SHIMMER_MILLIS, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmer",
    )
}
