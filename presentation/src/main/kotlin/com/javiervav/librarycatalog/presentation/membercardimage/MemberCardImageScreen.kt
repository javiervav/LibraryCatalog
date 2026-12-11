package com.javiervav.librarycatalog.presentation.membercardimage

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.core.view.WindowCompat
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.common.StoredImage
import kotlin.math.max
import kotlin.math.min

/** Zoom limits (design, section 5: up to 4x; 1x is the whole image fitted to the screen). */
internal const val MinImageScale = 1f
internal const val MaxImageScale = 4f

/** Scale a double tap zooms to when the image is fitted. */
internal const val DoubleTapImageScale = 2f

/** Above this the image counts as zoomed in: a double tap then goes back to the fitted image. */
private const val ZoomedThreshold = 1.01f

/**
 * Zoom and pan of the image, local to the screen (design, section 11). [offset] is the translation
 * in pixels of the centre of the image from the centre of the screen, applied after [scale].
 */
internal data class ImageTransform(val scale: Float = MinImageScale, val offset: Offset = Offset.Zero) {
    val isZoomed: Boolean get() = scale > ZoomedThreshold
}

/** Size of the image shown whole inside [container] (`ContentScale.Fit`), at scale 1. */
internal fun fittedImageSize(image: Size, container: Size): Size {
    if (image.width <= 0f || image.height <= 0f || container.width <= 0f || container.height <= 0f) {
        return container
    }
    val factor = min(container.width / image.width, container.height / image.height)
    return Size(image.width * factor, image.height * factor)
}

/**
 * Largest translation on each axis at [scale] that keeps the image covering the container (when the
 * scaled image is smaller than the container on an axis, the only valid translation there is 0).
 */
internal fun maxImageOffset(scale: Float, fitted: Size, container: Size): Offset = Offset(
    x = max(0f, (fitted.width * scale - container.width) / 2f),
    y = max(0f, (fitted.height * scale - container.height) / 2f),
)

/** The same transform with the scale in [MinImageScale]..[MaxImageScale] and the offset in bounds. */
internal fun ImageTransform.coerced(fitted: Size, container: Size): ImageTransform {
    val newScale = scale.coerceIn(MinImageScale, MaxImageScale)
    val limit = maxImageOffset(newScale, fitted, container)
    return ImageTransform(
        scale = newScale,
        offset = Offset(offset.x.coerceIn(-limit.x, limit.x), offset.y.coerceIn(-limit.y, limit.y)),
    )
}

/**
 * Applies a pinch/drag step. [focus] is the point that stays under the fingers, relative to the
 * centre of the container ([Offset.Zero] zooms around the centre). Always returns a coerced result.
 */
internal fun ImageTransform.transformedBy(
    zoomChange: Float,
    panChange: Offset,
    focus: Offset,
    fitted: Size,
    container: Size,
): ImageTransform {
    val base = coerced(fitted, container)
    val newScale = (base.scale * zoomChange).coerceIn(MinImageScale, MaxImageScale)
    val ratio = newScale / base.scale
    val newOffset = focus - (focus - base.offset) * ratio + panChange
    return ImageTransform(newScale, newOffset).coerced(fitted, container)
}

/**
 * Double tap at [tap] (relative to the centre of the container): from the fitted image it zooms to
 * [DoubleTapImageScale] around the tap; from any zoomed state it goes back to the fitted image.
 */
internal fun ImageTransform.afterDoubleTap(tap: Offset, fitted: Size, container: Size): ImageTransform {
    val base = coerced(fitted, container)
    if (base.isZoomed) return ImageTransform()
    return base.transformedBy(
        zoomChange = DoubleTapImageScale / base.scale,
        panChange = Offset.Zero,
        focus = tap,
        fitted = fitted,
        container = container,
    )
}

/** Keeps the zoom across rotation and the system saving the state (three floats). */
private val ImageTransformSaver = listSaver<ImageTransform, Float>(
    save = { listOf(it.scale, it.offset.x, it.offset.y) },
    restore = { ImageTransform(it[0], Offset(it[1], it[2])) },
)

/**
 * Full-screen card image (design, section 5; ui-models.md, 5e.7): the whole image on a black
 * background with a white X ("Cerrar") at the top start, pinch zoom from 1x to 4x, drag when
 * zoomed and double tap to zoom in or go back to the fitted image. No bars of its own and no
 * ViewModel. [onClose] is the X; back is handled by the navigation. If the file cannot be decoded
 * (it was removed after the card was drawn) the screen closes by itself.
 *
 * Zoom and pan are kept across rotation and re-fitted to the new size (coerced at every read).
 */
@Composable
fun MemberCardImageScreen(
    imagePath: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var transform by rememberSaveable(stateSaver = ImageTransformSaver) { mutableStateOf(ImageTransform()) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var imageSize by remember { mutableStateOf(IntSize.Zero) }
    val container = containerSize.toSize()
    val fitted = fittedImageSize(imageSize.toSize(), container)
    val shown = transform.coerced(fitted, container)

    LightSystemBarIcons()

    val transformableState = rememberTransformableState { zoomChange, panChange, _ ->
        // Pinch zooms around the centre; the drag moves the zoomed image.
        transform = transform.transformedBy(zoomChange, panChange, Offset.Zero, fitted, container)
    }

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .clipToBounds()
                .onSizeChanged { containerSize = it }
                .transformable(transformableState)
                .pointerInput(fitted, container) {
                    detectTapGestures(
                        onDoubleTap = { position ->
                            val fromCentre = position - Offset(container.width / 2f, container.height / 2f)
                            transform = transform.afterDoubleTap(fromCentre, fitted, container)
                        },
                    )
                },
        ) {
            StoredImage(
                imagePath = imagePath,
                contentDescription = null,
                modifier = Modifier.graphicsLayer {
                    scaleX = shown.scale
                    scaleY = shown.scale
                    translationX = shown.offset.x
                    translationY = shown.offset.y
                },
                onImageSizeKnown = { imageSize = it },
                unreadable = {
                    val close by rememberUpdatedState(onClose)
                    LaunchedEffect(Unit) { close() }
                },
            )
        }
        IconButton(
            onClick = onClose,
            modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(4.dp),
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_close),
                contentDescription = stringResource(R.string.newmembercard_close_description),
                tint = Color.White,
            )
        }
    }
}

/**
 * The background is black in both themes, so the system bar icons must be light while this screen
 * is shown. The previous appearance is restored when it leaves. The bars themselves stay visible
 * (no immersive mode).
 */
@Composable
private fun LightSystemBarIcons() {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(view) {
        val window = view.context.findActivity()?.window
        if (window == null) {
            onDispose {}
        } else {
            val controller = WindowCompat.getInsetsController(window, view)
            val lightStatus = controller.isAppearanceLightStatusBars
            val lightNavigation = controller.isAppearanceLightNavigationBars
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
            onDispose {
                controller.isAppearanceLightStatusBars = lightStatus
                controller.isAppearanceLightNavigationBars = lightNavigation
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
