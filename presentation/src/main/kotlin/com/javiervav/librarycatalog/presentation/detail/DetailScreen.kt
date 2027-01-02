package com.javiervav.librarycatalog.presentation.detail

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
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
import com.javiervav.librarycatalog.presentation.common.EnlargedCover
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import com.javiervav.librarycatalog.presentation.common.ThemeTargetUIModel
import com.javiervav.librarycatalog.presentation.common.enlargedCoverFadeMillis
import com.javiervav.librarycatalog.presentation.common.rememberAnimationsEnabled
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
    onAuthorClick: (authorId: String, authorName: String) -> Unit,
    onThemeClick: (ThemeTargetUIModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DetailScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack,
        onAuthorClick = onAuthorClick,
        onThemeClick = onThemeClick,
        modifier = modifier,
    )
}

/** Detail screen without state: renders every state of the design (ficha.md, "Estados"). */
@Composable
internal fun DetailScreen(
    state: DetailUIState,
    onEvent: (DetailUIEvent) -> Unit,
    onBack: () -> Unit,
    onAuthorClick: (authorId: String, authorName: String) -> Unit,
    onThemeClick: (ThemeTargetUIModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Kept here so that the top bar can show the title once the header scrolls away.
    val listState = rememberLazyListState()
    // Bottom of the title inside the header item, so the bar takes it over as soon as it is gone.
    var titleBottom by remember { mutableIntStateOf(Int.MAX_VALUE) }
    val halfBar = with(LocalDensity.current) { (TopBarHeight / 2).roundToPx() }
    val titleVisibleInBar by remember(halfBar) {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 ||
                listState.firstVisibleItemScrollOffset - halfBar >= titleBottom
        }
    }
    val barTitle = (state.load as? DetailLoadUIState.Content)?.book?.shortTitle

    // Enlarged cover layer (ui-models.md, 5g.3): element state of this screen, no ViewModel involved.
    var coverEnlarged by rememberSaveable { mutableStateOf(false) }
    val overlayShown = isCoverOverlayShown(coverEnlarged, state.load)
    val isContent = state.load is DetailLoadUIState.Content
    // After process death the detail comes back loading: the layer is not recovered.
    LaunchedEffect(isContent) { if (!isContent) coverEnlarged = false }
    val coverFocusRequester = remember { FocusRequester() }
    // Closing returns the focus to the cover box that opened the layer.
    var wasOverlayShown by remember { mutableStateOf(false) }
    LaunchedEffect(overlayShown) {
        if (wasOverlayShown && !overlayShown) {
            // The box may not be composed any more; then the system decides where the focus goes.
            runCatching { coverFocusRequester.requestFocus() }
        }
        wasOverlayShown = overlayShown
    }
    BackHandler(enabled = overlayShown) { coverEnlarged = false }
    val fadeMillis = enlargedCoverFadeMillis(rememberAnimationsEnabled())
    val retryFocusRequester = remember { FocusRequester() }

    Box(modifier = modifier) {
        Scaffold(
            modifier = if (overlayShown) Modifier.clearAndSetSemantics { } else Modifier,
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
                        titleShown = titleVisibleInBar,
                        onBack = onBack,
                        favorite = state.isFavorite.takeIf { state.showHeart() },
                        onHeartClick = { isFavorite -> onEvent(heartEvent(isFavorite)) },
                    )
                    when (val load = state.load) {
                        DetailLoadUIState.Loading -> DetailSkeleton()
                        is DetailLoadUIState.Content -> DetailContent(
                            book = load.book,
                            listState = listState,
                            onCoverEnlarge = { coverEnlarged = true },
                            coverFocusRequester = coverFocusRequester,
                            onAuthorClick = onAuthorClick,
                            onThemeClick = onThemeClick,
                            onTitleBottomChange = { titleBottom = it },
                        )
                        DetailLoadUIState.NotFound -> DetailNotFound(
                            showRemoveButton = state.showRemoveButton(),
                            onRemoveClick = { onEvent(DetailUIEvent.RemoveFavorite) },
                        )
                        is DetailLoadUIState.Error -> DetailError(
                            error = load.error,
                            onRetryClick = { onEvent(DetailUIEvent.Retry) },
                            retryFocusRequester = retryFocusRequester,
                        )
                    }
                }
                // Outside the top bar: on an error the heart is gone once the book is removed.
                FavoriteAnnouncer(
                    favorite = state.announcedFavorite(),
                    onRemoved = {
                        if (state.load is DetailLoadUIState.Error) retryFocusRequester.requestFocus()
                    },
                )
            }
        }
        val book = (state.load as? DetailLoadUIState.Content)?.book
        AnimatedVisibility(
            visible = overlayShown,
            enter = if (fadeMillis > 0) fadeIn(tween(fadeMillis)) else EnterTransition.None,
            exit = if (fadeMillis > 0) fadeOut(tween(fadeMillis)) else ExitTransition.None,
        ) {
            // Kept while the exit fade runs, when the book may already be gone from the state.
            val shownBook = remember { book }
            shownBook?.let {
                EnlargedCover(
                    coverIsbn = it.coverIsbn,
                    localCoverId = it.localCoverId,
                    title = it.title,
                    onClose = { coverEnlarged = false },
                )
            }
        }
    }
}

private val TopBarHeight = 56.dp
private const val TITLE_FADE_MILLIS = 200

/**
 * Small top bar: back arrow (48 dp target), the book title once scrolled and, on the right, the
 * favorite heart. [favorite] is null when the heart must not be shown.
 */
@Composable
private fun DetailTopBar(
    title: String?,
    titleShown: Boolean,
    onBack: () -> Unit,
    favorite: Boolean?,
    onHeartClick: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(TopBarHeight)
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
            val alpha by animateFloatAsState(
                targetValue = if (titleShown) 1f else 0f,
                animationSpec = tween(if (rememberAnimationsEnabled()) TITLE_FADE_MILLIS else 0),
                label = "barTitle",
            )
            // The title is already read as the heading of the content: not read twice.
            Text(
                text = title,
                modifier = Modifier
                    // The only weighted child: the heart (unweighted) is measured first and keeps
                    // its 48 dp whatever the title length.
                    .weight(1f)
                    .padding(start = 4.dp, end = 16.dp)
                    .graphicsLayer { this.alpha = alpha }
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
 * colour). The icon mirrors the database (no optimistic state).
 */
@Composable
private fun FavoriteHeart(isFavorite: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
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
}

/** Politely announces a change of the known favorite flag; [onRemoved] runs after a removal. */
@Composable
private fun FavoriteAnnouncer(favorite: Boolean?, onRemoved: () -> Unit, modifier: Modifier = Modifier) {
    var previous by remember { mutableStateOf<Boolean?>(null) }
    var announcement by remember { mutableStateOf<FavoriteAnnouncement?>(null) }
    LaunchedEffect(favorite) {
        announcement = favoriteAnnouncement(previous, favorite)
        previous = favorite
        if (announcement == FavoriteAnnouncement.Removed) onRemoved()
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
            modifier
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
    retryFocusRequester: FocusRequester,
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
            modifier = Modifier
                .heightIn(min = 48.dp)
                .focusRequester(retryFocusRequester)
                // A button is not focusable in touch mode, also the mode with TalkBack.
                .focusProperties { canFocus = true },
        ) {
            Text(stringResource(R.string.detail_action_retry))
        }
    }
}
