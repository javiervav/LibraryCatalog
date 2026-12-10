package com.javiervav.librarycatalog.presentation.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import com.javiervav.librarycatalog.presentation.search.CenteredMessage
import com.javiervav.librarycatalog.presentation.search.MaxContentWidth

/**
 * Detail screen with state: collects the state of its [viewModel] and forwards its events. The
 * ViewModel comes from the navigation entry (assisted injection, ADR-015); the book id never
 * reaches the UI (ADR-022).
 */
@Composable
fun DetailScreen(
    viewModel: DetailViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DetailScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack,
        modifier = modifier,
    )
}

/** Detail screen without state: renders every state of the design (ficha.md, "Estados"). */
@Composable
internal fun DetailScreen(
    state: DetailUIState,
    onEvent: (DetailUIEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Kept here so that the top bar can show the title once the header scrolls away.
    val listState = rememberLazyListState()
    val titleVisibleInBar by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 }
    }
    val barTitle = (state.load as? DetailLoadUIState.Content)?.book?.title?.takeIf { titleVisibleInBar }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(modifier = Modifier.widthIn(max = MaxContentWidth).fillMaxSize()) {
                DetailTopBar(
                    title = barTitle,
                    onBack = onBack,
                    favorite = state.isFavorite.takeIf { state.showHeart() },
                    onHeartClick = { isFavorite -> onEvent(heartEvent(isFavorite)) },
                )
                when (val load = state.load) {
                    DetailLoadUIState.Loading -> DetailSkeleton()
                    is DetailLoadUIState.Content -> DetailContent(
                        book = load.book,
                        listState = listState,
                    )
                    DetailLoadUIState.NotFound -> DetailNotFound(
                        showRemoveButton = state.showRemoveButton(),
                        onRemoveClick = { onEvent(DetailUIEvent.RemoveFavorite) },
                    )
                    is DetailLoadUIState.Error -> DetailError(
                        error = load.error,
                        onRetryClick = { onEvent(DetailUIEvent.Retry) },
                    )
                }
            }
        }
    }
}

/**
 * Small top bar: back arrow (48 dp target), the book title once scrolled and, on the right, the
 * favorite heart. [favorite] is null when the heart must not be shown.
 */
@Composable
private fun DetailTopBar(
    title: String?,
    onBack: () -> Unit,
    favorite: Boolean?,
    onHeartClick: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.detail_action_back),
            )
        }
        if (title != null) {
            // The title is already read as the heading of the content: not read twice.
            Text(
                text = title,
                modifier = Modifier
                    // The only weighted child: the heart (unweighted) is measured first and keeps
                    // its 48 dp whatever the title length.
                    .weight(1f)
                    .padding(start = 4.dp, end = 16.dp)
                    .clearAndSetSemantics { },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        } else {
            Spacer(Modifier.weight(1f))
        }
        if (favorite != null) {
            FavoriteHeart(isFavorite = favorite, onClick = { onHeartClick(favorite) })
        }
    }
}

/**
 * Heart button: outline when not a favorite, filled in primary when it is (shape, not only
 * colour). The icon mirrors the database (no optimistic state); a change of the known value is
 * announced politely.
 */
@Composable
private fun FavoriteHeart(isFavorite: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    var previous by remember { mutableStateOf<Boolean?>(null) }
    var announcement by remember { mutableStateOf<FavoriteAnnouncement?>(null) }
    LaunchedEffect(isFavorite) {
        announcement = favoriteAnnouncement(previous, isFavorite)
        previous = isFavorite
    }
    IconButton(onClick = onClick, modifier = modifier.size(48.dp)) {
        Icon(
            imageVector = ImageVector.vectorResource(
                if (isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border,
            ),
            contentDescription = stringResource(
                if (isFavorite) R.string.detail_favorite_remove_description else R.string.detail_favorite_add_description,
            ),
            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    announcement?.let { which ->
        val text = stringResource(
            when (which) {
                FavoriteAnnouncement.Added -> R.string.detail_favorite_added_announcement
                FavoriteAnnouncement.Removed -> R.string.detail_favorite_removed_announcement
            },
        )
        // Invisible node that carries the live region.
        Box(
            Modifier
                .size(1.dp)
                .semantics {
                    liveRegion = LiveRegionMode.Polite
                    contentDescription = text
                },
        )
    }
}

/** Design state 9: the book no longer exists. Announced with high priority; no "Reintentar". */
@Composable
private fun DetailNotFound(
    showRemoveButton: Boolean,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CenteredMessage(
        icon = ImageVector.vectorResource(R.drawable.ic_info),
        iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
        title = stringResource(R.string.detail_not_found_title),
        text = stringResource(R.string.detail_not_found_text),
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Assertive },
    ) {
        if (showRemoveButton) {
            FilledTonalButton(onClick = onRemoveClick, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.detail_action_remove_favorite))
            }
        }
    }
}

/** Design states 5 and 6. Announced with high priority (design, "Accesibilidad"). */
@Composable
private fun DetailError(
    error: ErrorUIModel,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (title, text) = when (error) {
        ErrorUIModel.NoConnection ->
            R.string.detail_error_no_connection_title to R.string.detail_error_no_connection_text
        ErrorUIModel.ServiceUnavailable ->
            R.string.detail_error_service_title to R.string.detail_error_service_text
    }
    CenteredMessage(
        icon = ImageVector.vectorResource(R.drawable.ic_error),
        iconTint = MaterialTheme.colorScheme.error,
        title = stringResource(title),
        text = stringResource(text),
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Assertive },
    ) {
        Button(
            onClick = onRetryClick,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.detail_action_retry))
        }
    }
}
