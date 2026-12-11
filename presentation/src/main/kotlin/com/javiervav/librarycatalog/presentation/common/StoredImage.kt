package com.javiervav.librarycatalog.presentation.common

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.IntSize
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.search.rememberShimmerProgress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** What a [StoredImage] is showing (ADR-043, point 3). Not part of any UIState. */
internal sealed interface StoredImageState {
    data object Loading : StoredImageState

    data class Loaded(val bitmap: ImageBitmap) : StoredImageState

    /** The file cannot be decoded (design state 5). */
    data object Unreadable : StoredImageState
}

/**
 * Image kept by the app (ADR-041), decoded here without any image library (ADR-043, point 3).
 * The image is shown whole (`ContentScale.Fit`) and its colours are never inverted in dark theme.
 *
 * - While decoding, or while [showSkeleton] is true (the card image is being replaced), a
 *   skeleton block is shown. The file is not read while [showSkeleton] is true: it may be
 *   deleted at any moment by the replacement.
 * - If the file cannot be decoded, [unreadable] is shown (design state 5).
 * - [onClick] is called when the loaded image is tapped; `null` makes it not clickable.
 * - [onImageSizeKnown] receives the pixel size of the decoded image once it is loaded.
 */
@Composable
internal fun StoredImage(
    imagePath: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    showSkeleton: Boolean = false,
    onClick: (() -> Unit)? = null,
    onImageSizeKnown: ((IntSize) -> Unit)? = null,
    unreadable: @Composable () -> Unit,
) {
    val state by produceState<StoredImageState>(StoredImageState.Loading, imagePath, showSkeleton) {
        value = StoredImageState.Loading
        if (!showSkeleton) {
            value = decodeStoredImage(imagePath)
        }
    }
    val current = state
    when {
        showSkeleton || current is StoredImageState.Loading -> {
            val loadingDescription = stringResource(R.string.membercards_image_loading_description)
            SkeletonBlock(
                progress = rememberShimmerProgress(),
                modifier = modifier
                    .fillMaxSize()
                    .clearAndSetSemantics { this.contentDescription = loadingDescription },
            )
        }
        current is StoredImageState.Loaded -> {
            LaunchedEffect(current.bitmap) {
                onImageSizeKnown?.invoke(IntSize(current.bitmap.width, current.bitmap.height))
            }
            Image(
                bitmap = current.bitmap,
                contentDescription = contentDescription,
                modifier = modifier
                    .fillMaxSize()
                    .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
                contentScale = ContentScale.Fit,
            )
        }
        else -> unreadable()
    }
}

private suspend fun decodeStoredImage(path: String): StoredImageState = withContext(Dispatchers.IO) {
    val bitmap = BitmapFactory.decodeFile(path)
    if (bitmap == null) StoredImageState.Unreadable else StoredImageState.Loaded(bitmap.asImageBitmap())
}
