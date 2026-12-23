package com.javiervav.librarycatalog.presentation.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImagePainter
import coil3.compose.rememberAsyncImagePainter
import com.javiervav.librarycatalog.presentation.R

/**
 * Enlarged cover layer of the detail screen (design portada-ampliada.md; ui-models.md, 5g.2): the
 * whole image on a black background, a white X at the top start, no visible text, no zoom.
 *
 * It asks for the SAME key with the same options as the cover box (no `ImageRequest`, no size, no
 * cache policy of its own; ADR-055, point 2 A), so the original image is a memory-cache hit.
 * Together with [CoverImage], the only composable that requests covers. A tap anywhere, the X and
 * Escape call [onClose]; back is handled by the caller. If the image fails before anything was
 * painted, the layer closes itself without a message.
 */
@Composable
internal fun EnlargedCover(
    coverIsbn: String?,
    localCoverId: String?,
    title: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val key = coverImageKeyFor(coverIsbn, localCoverId)
    val painter = rememberAsyncImagePainter(
        model = key,
        contentScale = ContentScale.Fit,
        filterQuality = FilterQuality.High,
    )
    val state by painter.state.collectAsState()
    var anythingPainted by remember { mutableStateOf(false) }
    val hasPainter = state.painter != null
    LaunchedEffect(hasPainter) { if (hasPainter) anythingPainted = true }

    val close by rememberUpdatedState(onClose)
    val failed = state is AsyncImagePainter.State.Error
    LaunchedEffect(failed, anythingPainted) {
        if (shouldCloseEnlargedCover(failed, anythingPainted)) close()
    }

    LightSystemBarIcons()

    val description = stringResource(R.string.detail_cover_enlarged_description, title)
    val closeFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { closeFocus.requestFocus() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .semantics { paneTitle = description }
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && event.key == Key.Escape) {
                    close()
                    true
                } else {
                    false
                }
            }
            .pointerInput(Unit) { detectTapGestures(onTap = { close() }) },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(CoverDefaults.EnlargedMargin),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painter,
                contentDescription = description,
                modifier = Modifier
                    .sizeIn(
                        maxWidth = CoverDefaults.EnlargedMaxWidth,
                        maxHeight = CoverDefaults.EnlargedMaxHeight,
                    )
                    .fillMaxSize(),
                alignment = Alignment.Center,
                contentScale = ContentScale.Fit,
            )
        }
        IconButton(
            onClick = onClose,
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(4.dp)
                .focusRequester(closeFocus),
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_close),
                contentDescription = stringResource(R.string.detail_cover_enlarged_close_description),
                tint = Color.White,
            )
        }
    }
}

/** Pure rule, unit-tested: closes by itself only if it failed before painting anything (state 6). */
internal fun shouldCloseEnlargedCover(failed: Boolean, anythingPainted: Boolean): Boolean =
    failed && !anythingPainted

/** Pure rule, unit-tested: 200 ms, or no fade with system animations off. */
internal fun enlargedCoverFadeMillis(animationsEnabled: Boolean): Int =
    if (animationsEnabled) CoverDefaults.ENLARGED_FADE_MILLIS else 0
