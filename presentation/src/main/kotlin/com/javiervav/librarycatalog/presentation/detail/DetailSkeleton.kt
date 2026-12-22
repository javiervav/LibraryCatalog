package com.javiervav.librarycatalog.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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

/**
 * Design state 2: bars for title, author and year, a section title and two phantom copy cards,
 * with a soft shimmer. Hidden from screen readers, which hear "Cargando ficha…" instead
 * (polite live region). No shimmer if system animations are off.
 */
@Composable
internal fun DetailSkeleton(modifier: Modifier = Modifier) {
    val announcement = stringResource(R.string.detail_loading_announcement)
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
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp)
                .clearAndSetSemantics { },
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Same stacking rule as the real header, so it does not jump (ui-models.md, 5f.4).
            DetailHeaderLayout(
                cover = {
                    SkeletonBlock(
                        progress = progress,
                        modifier = Modifier.size(CoverDefaults.DetailWidth, CoverDefaults.DetailHeight),
                        cornerRadius = CoverDefaults.CornerRadius,
                    )
                },
            ) {
                SkeletonBar(0.72f, 28.dp, progress)
                Spacer(Modifier.height(8.dp))
                SkeletonBar(0.44f, 16.dp, progress)
                Spacer(Modifier.height(8.dp))
                SkeletonBar(0.16f, 14.dp, progress)
            }
            Box(Modifier.height(8.dp))
            SkeletonBar(0.40f, 18.dp, progress)
            repeat(2) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SkeletonBar(0.34f, 16.dp, progress)
                    SkeletonBar(0.52f, 22.dp, progress)
                    SkeletonBar(0.40f, 16.dp, progress)
                }
            }
        }
    }
}
