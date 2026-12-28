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
import androidx.compose.ui.Alignment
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

private const val SKELETON_ROWS = 5

// Bar widths (title, call number, room) per phantom row, in the shape of a favorite.
private val skeletonWidths = listOf(
    listOf(0.74f, 0.45f, 0.36f),
    listOf(0.60f, 0.52f, 0.42f),
    listOf(0.82f, 0.40f, 0.34f),
)

/**
 * Loading state (favoritos-cuadricula.md, section 6): phantom rows with a soft shimmer. Hidden
 * from screen readers, which hear "Cargando favoritos…" instead (polite live region). No shimmer
 * if system animations are off.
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
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            repeat(SKELETON_ROWS) { index ->
                val (title, callNumber, room) = skeletonWidths[index % skeletonWidths.size]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(start = 8.dp, top = 8.dp, end = 4.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(CoverDefaults.FavoriteGap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Same box as the cover of the row, so the height does not change on arrival.
                    SkeletonBlock(
                        progress = progress,
                        modifier = Modifier.size(CoverDefaults.FavoriteWidth, CoverDefaults.FavoriteHeight),
                        cornerRadius = CoverDefaults.CornerRadius,
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SkeletonBar(title, 14.dp, progress)
                        SkeletonBar(callNumber, 14.dp, progress)
                        SkeletonBar(room, 12.dp, progress)
                    }
                    // The 40 dp circle centred in the 48 dp slot.
                    SkeletonBlock(
                        progress = progress,
                        modifier = Modifier.padding(4.dp).size(40.dp),
                        cornerRadius = 20.dp,
                    )
                }
            }
        }
    }
}
