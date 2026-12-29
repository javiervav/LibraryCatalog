package com.javiervav.librarycatalog.presentation.comicnews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.javiervav.librarycatalog.presentation.common.newsCoverBox
import com.javiervav.librarycatalog.presentation.search.SkeletonBar
import com.javiervav.librarycatalog.presentation.search.rememberShimmerProgress

private const val SKELETON_CELLS = 12

/**
 * Design state 1: phantom cells (cover and two bars) with the columns and measures of the grid.
 * Hidden from screen readers, which hear "Cargando novedades…" instead (polite live region). No
 * shimmer if system animations are off.
 */
@Composable
internal fun ComicNewsSkeleton(columns: Int, modifier: Modifier = Modifier) {
    val announcement = stringResource(R.string.comicnews_loading_announcement)
    val progress = rememberShimmerProgress()
    Box(modifier = modifier.fillMaxSize()) {
        Box(
            Modifier
                .size(1.dp)
                .semantics {
                    liveRegion = LiveRegionMode.Polite
                    contentDescription = announcement
                },
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = Modifier
                .fillMaxSize()
                .clearAndSetSemantics { },
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            userScrollEnabled = false,
        ) {
            items(SKELETON_CELLS) {
                Box(contentAlignment = Alignment.TopCenter) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = CoverDefaults.NewsMaxWidth)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SkeletonBlock(
                            progress = progress,
                            modifier = Modifier.newsCoverBox(),
                            cornerRadius = CoverDefaults.CornerRadius,
                        )
                        SkeletonBar(1f, 10.dp, progress)
                        SkeletonBar(0.6f, 10.dp, progress)
                    }
                }
            }
        }
    }
}
