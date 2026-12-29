package com.javiervav.librarycatalog.presentation.common

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import coil3.decode.DataSource
import com.javiervav.librarycatalog.domain.model.CoverImageKey
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.search.rememberShimmerProgress
import kotlin.math.min
import kotlin.math.roundToInt

/** Where the cover box is used; the measures come from [CoverDefaults]. */
internal enum class CoverSize { LIST, FAVORITE, DETAIL, NEWS }

/** The comic news box, shared with its skeleton: the column width, capped, in 2:3. */
internal fun Modifier.newsCoverBox(): Modifier =
    widthIn(max = CoverDefaults.NewsMaxWidth)
        .fillMaxWidth()
        .aspectRatio(CoverDefaults.NEWS_ASPECT_RATIO)

/**
 * Cover box (design portadas.md, sections 5 to 9): fixed size in dp (NEWS follows its column), the image shown whole
 * (never cropped), with its background, border and corners fitted to the painted image
 * (start-aligned in DETAIL, centered elsewhere), the app's own filler without a cover key or on
 * any failure, a skeleton while it loads. Decorative by default: no spoken text, out of the focus
 * order, no click
 * of its own (the card that contains it receives the touch). Only with [onEnlarge] (the detail header)
 * and a painted image (Coil `Success`) is the whole box a single button "Ampliar portada"
 * (ui-models.md, 5g.1); skeleton, filler and error never respond nor take focus.
 * [topStartLabel] is drawn last, at the top start corner of the painted image (of the box without
 * one).
 */
@Composable
internal fun CoverImage(
    coverIsbn: String?,
    localCoverId: String?,
    size: CoverSize,
    modifier: Modifier = Modifier,
    onEnlarge: (() -> Unit)? = null,
    topStartLabel: (@Composable () -> Unit)? = null,
) {
    val boxModifier: Modifier
    val iconSize: Dp
    when (size) {
        CoverSize.LIST -> {
            boxModifier = Modifier.size(CoverDefaults.ListWidth, CoverDefaults.ListHeight)
            iconSize = CoverDefaults.ListPlaceholderIcon
        }
        CoverSize.FAVORITE -> {
            boxModifier = Modifier.size(CoverDefaults.FavoriteWidth, CoverDefaults.FavoriteHeight)
            iconSize = CoverDefaults.FavoritePlaceholderIcon
        }
        CoverSize.DETAIL -> {
            boxModifier = Modifier.size(CoverDefaults.DetailWidth, CoverDefaults.DetailHeight)
            iconSize = CoverDefaults.DetailPlaceholderIcon
        }
        CoverSize.NEWS -> {
            boxModifier = Modifier.newsCoverBox()
            iconSize = CoverDefaults.NewsPlaceholderIcon
        }
    }
    val shape = RoundedCornerShape(CoverDefaults.CornerRadius)
    val imageAlignment = if (size == CoverSize.DETAIL) Alignment.CenterStart else Alignment.Center
    val key = coverImageKeyFor(coverIsbn, localCoverId)
    Box(
        modifier
            .then(boxModifier)
            .clip(shape)
            // With a key, RemoteCover sets the semantics (button or decorative) once it knows the state.
            .then(if (key == null) Modifier.clearAndSetSemantics { } else Modifier),
    ) {
        // Design state 5: remembered on this instance; the key may arrive after the first composition.
        val startedWithoutKey = remember { key == null }
        if (key == null) {
            CoverPlaceholder(iconSize)
            CoverLabel(Size.Unspecified, imageAlignment, topStartLabel)
        } else {
            RemoteCover(
                key = key,
                iconSize = iconSize,
                shape = shape,
                startedWithoutKey = startedWithoutKey,
                imageAlignment = imageAlignment,
                onEnlarge = onEnlarge,
                topStartLabel = topStartLabel,
            )
        }
    }
}

@Composable
private fun RemoteCover(
    key: CoverImageKey,
    iconSize: Dp,
    shape: RoundedCornerShape,
    startedWithoutKey: Boolean,
    imageAlignment: Alignment,
    onEnlarge: (() -> Unit)?,
    topStartLabel: (@Composable () -> Unit)?,
) {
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

    val appearance = coverLoadingAppearance(startedWithoutKey)
    // The cover on top of the image: the skeleton, or (key arrived late) the filler until Success.
    val overlayVisible = when (appearance) {
        CoverLoadingAppearance.SKELETON -> loading
        CoverLoadingAppearance.PLACEHOLDER -> state !is AsyncImagePainter.State.Success
    }
    val fade = shouldFadeCoverOverlay(
        startedWithoutKey = startedWithoutKey,
        skeletonShown = skeletonShown,
        fromMemoryCache = (state as? AsyncImagePainter.State.Success)?.result?.dataSource == DataSource.MEMORY_CACHE,
        animationsEnabled = animationsEnabled,
    )
    // The skeleton appears at once and, if [fade] holds, fades out while the content shows below.
    val animatedAlpha by animateFloatAsState(
        targetValue = if (overlayVisible) 1f else 0f,
        animationSpec = if (!overlayVisible && fade) tween(CoverDefaults.FADE_MILLIS) else snap(),
        label = "coverSkeletonAlpha",
    )
    val overlayAlpha = if (overlayVisible) 1f else if (fade) animatedAlpha else 0f

    val enlargeable = isCoverEnlargeable(
        hasOnEnlarge = onEnlarge != null,
        imagePainted = state is AsyncImagePainter.State.Success,
    )
    val enlargeDescription = stringResource(R.string.detail_cover_enlarge_description)
    val semanticsModifier = if (enlargeable && onEnlarge != null) {
        Modifier
            .clickable(role = Role.Button, onClick = onEnlarge)
            .clearAndSetSemantics {
                role = Role.Button
                contentDescription = enlargeDescription
            }
    } else {
        Modifier.clearAndSetSemantics { }
    }

    // Unspecified until Success: the frame then fills the box.
    val success = state as? AsyncImagePainter.State.Success
    val imageSize = success?.painter?.intrinsicSize ?: Size.Unspecified

    Box(Modifier.fillMaxSize().then(semanticsModifier)) {
        // The painter is always drawn (even while loading, when it paints nothing): Coil waits for
        // the draw size before it starts the request.
        if (state is AsyncImagePainter.State.Error) {
            CoverPlaceholder(iconSize)
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = imageAlignment) {
                Box(
                    Modifier
                        .fittedCover(imageSize)
                        .clip(shape)
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                        .border(
                            width = CoverDefaults.BorderWidth,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            shape = shape,
                        ),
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
        }
        if (overlayAlpha > 0f) {
            val overlayModifier = Modifier.graphicsLayer { alpha = overlayAlpha }
            when (appearance) {
                CoverLoadingAppearance.SKELETON -> CoverSkeleton(overlayModifier)
                CoverLoadingAppearance.PLACEHOLDER -> Box(overlayModifier) { CoverPlaceholder(iconSize) }
            }
        }
        CoverLabel(imageSize, imageAlignment, topStartLabel)
    }
}

@Composable
private fun CoverLabel(
    imageSize: Size,
    imageAlignment: Alignment,
    label: (@Composable () -> Unit)?,
) {
    if (label == null) return
    Box(Modifier.fillMaxSize(), contentAlignment = imageAlignment) {
        Box(Modifier.fittedCover(imageSize)) { label() }
    }
}

/** Takes the size of [fittedCoverFrame] within the cover box. */
private fun Modifier.fittedCover(imageSize: Size): Modifier = layout { measurable, constraints ->
    val frame = fittedCoverFrame(
        box = IntSize(constraints.maxWidth, constraints.maxHeight),
        image = imageSize,
        border = CoverDefaults.BorderWidth.roundToPx(),
    )
    val placeable = measurable.measure(Constraints.fixed(frame.width, frame.height))
    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
}

/**
 * Pure rule, unit-tested: the largest frame inside [box] whose area within the [border] keeps the
 * image proportion; the whole box without a usable image size.
 */
internal fun fittedCoverFrame(box: IntSize, image: Size, border: Int): IntSize {
    val width = box.width - 2 * border
    val height = box.height - 2 * border
    val usableImage = image.isSpecified && image.width > 0f && image.height > 0f
    if (!usableImage || width <= 0 || height <= 0) return box
    val scale = min(width / image.width, height / image.height)
    return IntSize(
        (image.width * scale).roundToInt() + 2 * border,
        (image.height * scale).roundToInt() + 2 * border,
    )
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

/** Pure rule, unit-tested: a button only where asked and only with a painted image (Success). */
internal fun isCoverEnlargeable(hasOnEnlarge: Boolean, imagePainted: Boolean): Boolean =
    hasOnEnlarge && imagePainted

/** Pure rule, unit-tested: ISBN first, then the local record, else null (app placeholder, no request). */
internal fun coverImageKeyFor(coverIsbn: String?, localCoverId: String?): CoverImageKey? =
    coverIsbn?.let { CoverImageKey.Isbn(it) } ?: localCoverId?.let { CoverImageKey.LocalRecord(it) }

/** Pure rule, unit-tested: fade only from a skeleton that was actually shown. */
internal fun shouldFadeCover(
    skeletonShown: Boolean,
    fromMemoryCache: Boolean,
    animationsEnabled: Boolean,
): Boolean = skeletonShown && !fromMemoryCache && animationsEnabled

/** What the cover box shows while the image loads. */
internal enum class CoverLoadingAppearance { SKELETON, PLACEHOLDER }

/** Pure rule, unit-tested: a box that started without a key shows the filler, not a skeleton (design state 5). */
internal fun coverLoadingAppearance(startedWithoutKey: Boolean): CoverLoadingAppearance =
    if (startedWithoutKey) CoverLoadingAppearance.PLACEHOLDER else CoverLoadingAppearance.SKELETON

/**
 * Pure rule, unit-tested: with a late key the fade from the filler to the image needs only active
 * animations (no memory-cache exception: the change is visible); otherwise [shouldFadeCover].
 */
internal fun shouldFadeCoverOverlay(
    startedWithoutKey: Boolean,
    skeletonShown: Boolean,
    fromMemoryCache: Boolean,
    animationsEnabled: Boolean,
): Boolean = if (startedWithoutKey) animationsEnabled else shouldFadeCover(skeletonShown, fromMemoryCache, animationsEnabled)
