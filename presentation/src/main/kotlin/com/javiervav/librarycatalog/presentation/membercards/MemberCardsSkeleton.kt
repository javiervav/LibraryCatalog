package com.javiervav.librarycatalog.presentation.membercards

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.javiervav.librarycatalog.presentation.common.SkeletonBlock
import com.javiervav.librarycatalog.presentation.search.rememberShimmerProgress

/**
 * Design state 1: a name bar, a big image block and two button blocks, with the soft shimmer of
 * the rest of the app (none if system animations are off). Hidden from screen readers, which
 * hear "Cargando tarjetas…" instead (polite live region).
 */
@Composable
internal fun MemberCardsSkeleton(modifier: Modifier = Modifier) {
    val announcement = stringResource(R.string.membercards_loading_announcement)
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                .clearAndSetSemantics { },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SkeletonBlock(progress, Modifier.fillMaxWidth(0.5f).height(32.dp))
            SkeletonBlock(progress, Modifier.fillMaxWidth().weight(1f), cornerRadius = 16.dp)
            Row(
                modifier = Modifier.padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SkeletonBlock(progress, Modifier.width(120.dp).height(32.dp))
                SkeletonBlock(progress, Modifier.width(80.dp).height(32.dp))
            }
        }
    }
}
