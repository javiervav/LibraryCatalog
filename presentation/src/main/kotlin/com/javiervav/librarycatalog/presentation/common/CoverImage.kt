package com.javiervav.librarycatalog.presentation.common

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import coil3.decode.DataSource
import com.javiervav.librarycatalog.domain.model.CoverImageKey
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.search.rememberShimmerProgress

/** Where the cover box is used; the measures come from [CoverDefaults]. */
internal enum class CoverSize { LIST, DETAIL }

/**
 * Cover box (design portadas.md, sections 5 to 9): fixed size in dp, the image shown whole
 * (never cropped, nothing drawn over it), the app's own filler without a cover key or on any failure,
 * a skeleton while it loads. Decorative: no spoken text, out of the focus order, no click of its
 * own (the card that contains it receives the touch).
 */
@Composable
internal fun CoverImage(
    coverIsbn: String?,
    localCoverId: String?,
    size: CoverSize,
    modifier: Modifier = Modifier,
) {
    val boxWidth: Dp
    val boxHeight: Dp
    val iconSize: Dp
    when (size) {
        CoverSize.LIST -> {
            boxWidth = CoverDefaults.ListWidth
            boxHeight = CoverDefaults.ListHeight
            iconSize = CoverDefaults.ListPlaceholderIcon
        }
        CoverSize.DETAIL -> {
            boxWidth = CoverDefaults.DetailWidth
            boxHeight = CoverDefaults.DetailHeight
            iconSize = CoverDefaults.DetailPlaceholderIcon
        }
    }
    val shape = RoundedCornerShape(CoverDefaults.CornerRadius)
    Box(
        modifier
            .size(boxWidth, boxHeight)
            .clip(shape)
            .clearAndSetSemantics { },
    ) {
        val key = coverImageKeyFor(coverIsbn, localCoverId)
        if (key == null) {
            CoverPlaceholder(iconSize)
        } else {
            RemoteCover(key, iconSize, shape)
        }
    }
}

@Composable
private fun RemoteCover(key: CoverImageKey, iconSize: Dp, shape: RoundedCornerShape) {
    val painter = rememberAsyncImagePainter(
        model = key,
        contentScale = ContentScale.Fit,
    )
    val state by painter.state.collectAsState()
    val animationsEnabled = rememberAnimationsEnabled()

    // True once a Loading state has been composed: only then is there a skeleton to fade from.
    var skeletonShown by remember(key) { mutableStateOf(false) }
    val loading = state is AsyncImagePainter.State.Loading
    LaunchedEffect(loading) {
        if (loading) skeletonShown = true
    }

    val fade = shouldFadeCover(
        skeletonShown = skeletonShown,
        fromMemoryCache = (state as? AsyncImagePainter.State.Success)?.result?.dataSource == DataSource.MEMORY_CACHE,
        animationsEnabled = animationsEnabled,
    )
    // The skeleton appears at once and, if [fade] holds, fades out while the content shows below.
    val animatedAlpha by animateFloatAsState(
        targetValue = if (loading) 1f else 0f,
        animationSpec = if (!loading && fade) tween(CoverDefaults.FADE_MILLIS) else snap(),
        label = "coverSkeletonAlpha",
    )
    val skeletonAlpha = if (loading) 1f else if (fade) animatedAlpha else 0f

    // The painter is always drawn (even while loading, when it paints nothing): Coil waits for
    // the draw size before it starts the request.
    if (state is AsyncImagePainter.State.Error) {
        CoverPlaceholder(iconSize)
    } else {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                .border(CoverDefaults.BorderWidth, MaterialTheme.colorScheme.outlineVariant, shape),
        ) {
            Image(
                painter = painter,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(CoverDefaults.BorderWidth),
                alignment = Alignment.Center,
                contentScale = ContentScale.Fit,
            )
        }
    }
    if (skeletonAlpha > 0f) {
        CoverSkeleton(Modifier.graphicsLayer { alpha = skeletonAlpha })
    }
}

@Composable
private fun CoverSkeleton(modifier: Modifier = Modifier) {
    val progress = rememberShimmerProgress()
    SkeletonBlock(
        progress = progress,
        modifier = modifier.fillMaxSize(),
        cornerRadius = CoverDefaults.CornerRadius,
    )
}

@Composable
private fun CoverPlaceholder(iconSize: Dp) {
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_open_book),
            contentDescription = null,
            modifier = Modifier.size(iconSize),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Pure rule, unit-tested: ISBN first, then the local record, else null (app placeholder, no request). */
internal fun coverImageKeyFor(coverIsbn: String?, localCoverId: String?): CoverImageKey? =
    coverIsbn?.let { CoverImageKey.Isbn(it) } ?: localCoverId?.let { CoverImageKey.LocalRecord(it) }

/** Pure rule, unit-tested: fade only from a skeleton that was actually shown. */
internal fun shouldFadeCover(
    skeletonShown: Boolean,
    fromMemoryCache: Boolean,
    animationsEnabled: Boolean,
): Boolean = skeletonShown && !fromMemoryCache && animationsEnabled
