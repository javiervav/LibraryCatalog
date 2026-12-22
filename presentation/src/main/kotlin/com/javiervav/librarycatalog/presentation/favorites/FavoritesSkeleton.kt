package com.javiervav.librarycatalog.presentation.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.common.CoverDefaults
import com.javiervav.librarycatalog.presentation.common.SkeletonBlock
import com.javiervav.librarycatalog.presentation.search.SkeletonBar
import com.javiervav.librarycatalog.presentation.search.rememberShimmerProgress

private const val SKELETON_CARDS = 3

// Bar widths (title, call number, room, state) per phantom card, in the shape of a favorite.
private val skeletonWidths = listOf(
    listOf(0.74f, 0.36f, 0.30f, 0.46f),
    listOf(0.60f, 0.42f, 0.34f, 0.40f),
    listOf(0.82f, 0.34f, 0.28f, 0.48f),
)

/**
 * Design state 2: three phantom cards with a soft shimmer. Hidden from screen readers, which hear
 * "Cargando favoritos…" instead (polite live region). No shimmer if system animations are off.
 */
@Composable
internal fun FavoritesSkeleton(modifier: Modifier = Modifier) {
    val announcement = stringResource(R.string.favorites_loading_announcement)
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
                val (title, callNumber, room, state) = skeletonWidths[index]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(CoverDefaults.ListGap),
                ) {
                    // Same box as the cover of the card, so the height does not change on arrival.
                    SkeletonBlock(
                        progress = progress,
                        modifier = Modifier.size(CoverDefaults.ListWidth, CoverDefaults.ListHeight),
                        cornerRadius = CoverDefaults.CornerRadius,
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SkeletonBar(title, 16.dp, progress)
                        SkeletonBar(callNumber, 18.dp, progress)
                        SkeletonBar(room, 14.dp, progress)
                        SkeletonBar(state, 16.dp, progress)
                    }
                }
            }
        }
    }
}
