package com.javiervav.librarycatalog.presentation.favorites

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.common.rememberAnimationsEnabled
import com.javiervav.librarycatalog.presentation.search.CenteredMessage
import com.javiervav.librarycatalog.presentation.search.MaxContentWidth
import kotlinx.coroutines.flow.drop

/**
 * Favorites screen with state: gets its [FavoritesViewModel] and collects its state.
 * [scrollToTopRequest] is a counter: the list goes to the top when it changes after the screen
 * entered the composition (navigation.md, 6.3; connected in step F11). [onMoveModeChange] reports
 * whether the move mode is on, so the navigation can hide its bottom bar (ADR-056, point 3a).
 */
@Composable
fun FavoritesScreen(
    onBookClick: (bookId: String) -> Unit,
    modifier: Modifier = Modifier,
    scrollToTopRequest: Int = 0,
    onMoveModeChange: (Boolean) -> Unit = {},
    viewModel: FavoritesViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    FavoritesScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBookClick = onBookClick,
        modifier = modifier,
        scrollToTopRequest = scrollToTopRequest,
        onMoveModeChange = onMoveModeChange,
    )
}

/**
 * Favorites screen without state: renders every state of the design
 * (favoritos-cuadricula.md, section 6). A favorite is only removed from its detail (ADR-058). The
 * move mode (ui-models.md, 5c.11) is UI-element state kept here (ADR-056); the list reads it and
 * the two bars act on it.
 */
@Composable
internal fun FavoritesScreen(
    state: FavoritesUIState,
    onEvent: (FavoritesUIEvent) -> Unit,
    onBookClick: (bookId: String) -> Unit,
    modifier: Modifier = Modifier,
    scrollToTopRequest: Int = 0,
    onMoveModeChange: (Boolean) -> Unit = {},
) {
    var focusTarget by remember { mutableStateOf<FocusTarget?>(null) }
    val cardFocus = remember { FocusRequester() }
    val ids = (state as? FavoritesUIState.Content)?.favorites?.map { it.id }.orEmpty()

    // Move mode (ADR-056): the marked card and the draft order survive rotation and process death.
    val move = rememberSaveable(saver = FavoritesMoveState.Saver) { FavoritesMoveState() }
    val listState = rememberLazyListState()
    val haptic = LocalHapticFeedback.current
    val animationsEnabled = rememberAnimationsEnabled()
    val keepVisibleMarginPx = with(LocalDensity.current) { KeepVisibleMargin.toPx() }
    // Order painted (M1): the draft in the mode, the pending one after it, else the state's.
    val displayed = remember(state, move.displayOrder) {
        val favorites = (state as? FavoritesUIState.Content)?.favorites.orEmpty()
        move.displayOrder?.let { favorites.arrangedBy(it) } ?: favorites
    }
    val currentOnMoveModeChange by rememberUpdatedState(onMoveModeChange)
    // The enter, "Listo" and X handlers report the change themselves, in the same frame as the
    // screen's own bars swap, so the navigation bar does not show for one frame next to the move
    // bar. This effect only reconciles the other paths (M10 and restore after rotation); it is
    // idempotent for the navigation indicator.
    LaunchedEffect(move.isActive) { currentOnMoveModeChange(move.isActive) }
    val announcer = remember { MoveAnnouncer() }

    // M9 and M10: drop the pending order once the state has it (also when it was just set); leave
    // the mode without saving if the card vanished or fewer than two favorites are left. Never
    // with Loading: its empty list would end a mode restored after process death.
    LaunchedEffect(state, move.pendingOrder) {
        when (state) {
            is FavoritesUIState.Content -> move.onFavoritesChanged(state.favorites)
            FavoritesUIState.Empty -> move.onFavoritesChanged(emptyList())
            FavoritesUIState.Loading -> Unit
        }
    }

    // M6: after a step, bring the marked card back into view once the new order is laid out.
    // Each step makes a new request: a newer one cancels the previous effect (and its scroll), so
    // a fast repetition never queues scrolls. The delta is always taken from the latest layout.
    var keepVisibleRequest by remember { mutableStateOf<KeepVisibleRequest?>(null) }
    LaunchedEffect(keepVisibleRequest) {
        val request = keepVisibleRequest ?: return@LaunchedEffect
        val id = move.movingId ?: return@LaunchedEffect
        withFrameNanos { }
        listState.keepVisible(
            id = id,
            order = displayed.map { it.id },
            marginPx = keepVisibleMarginPx,
            animate = request.animate && animationsEnabled,
        )
    }

    /** M13: announces the position of [id] in [order] if the rules say so. */
    fun announceMove(id: String, order: List<String>, repeating: Boolean, released: Boolean) {
        val favorites = (state as? FavoritesUIState.Content)?.favorites ?: return
        val title = favorites.firstOrNull { it.id == id }?.title ?: return
        announcer.announce(title, order.indexOf(id) + 1, order.size, repeating, released)
    }

    fun enterMove(id: String) {
        if (move.enter(id, displayed.map { it.id })) {
            announcer.reset()
            focusTarget = FocusTarget.Card(id)
            currentOnMoveModeChange(true)
        }
    }

    /**
     * One step of a tap ([repeating] false) or of the hold-to-repeat. Returns whether the order
     * changed.
     */
    fun applyStep(step: MoveStep, repeating: Boolean): Boolean {
        if (!move.step(step)) return false
        val id = move.movingId ?: return false
        val order = move.draftOrder ?: return false
        // M4: a brief tick when the card reaches the first or the last position.
        if (order.first() == id || order.last() == id) {
            haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
        }
        announceMove(id, order, repeating = repeating, released = false)
        // M6: animated after a tap, instant during the repetition.
        val sequence = (keepVisibleRequest?.sequence ?: 0) + 1
        keepVisibleRequest = KeepVisibleRequest(sequence, animate = !repeating)
        return true
    }

    /** M13: a press that repeated has ended; announce where the card is, once. */
    fun endRepeat() {
        val id = move.movingId ?: return
        val order = move.draftOrder ?: return
        announceMove(id, order, repeating = true, released = true)
    }

    /** M12: a TalkBack action outside the mode moves, saves and announces at once. */
    fun moveFromAction(id: String, step: MoveStep) {
        val sent = move.moveOutsideMode(id, step, displayed.map { it.id }) ?: return
        onEvent(FavoritesUIEvent.Reorder(sent))
        announceMove(id, sent, repeating = false, released = false)
    }

    /** M7: "Listo" and back keep what was done and send one Reorder, only if the order changed. */
    fun finishMove() {
        val id = move.movingId ?: return
        move.done(ids)?.let { onEvent(FavoritesUIEvent.Reorder(it)) }
        announcer.reset()
        focusTarget = FocusTarget.Card(id)
        currentOnMoveModeChange(false)
    }

    /** M8: the X discards the draft and sends nothing. */
    fun cancelMove() {
        val id = move.movingId ?: return
        move.cancel()
        announcer.reset()
        focusTarget = FocusTarget.Card(id)
        currentOnMoveModeChange(false)
    }

    BackHandler(enabled = move.isActive) { finishMove() }

    LaunchedEffect(focusTarget) {
        val target = focusTarget ?: return@LaunchedEffect
        // Wait for the frame in which the target has its focus modifier applied and laid out.
        withFrameNanos { }
        try {
            when (target) {
                is FocusTarget.Card -> cardFocus.requestFocus()
            }
        } catch (_: IllegalStateException) {
            // The target is not on screen any more: nothing to focus.
        }
        focusTarget = null
    }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            val markedId = move.movingId
            val order = move.draftOrder
            if (markedId != null && order != null) {
                FavoritesMoveBar(
                    available = availableSteps(order, markedId),
                    onStep = { applyStep(it, repeating = false) },
                    onRepeatStep = { applyStep(it, repeating = true) },
                    onRepeatEnd = ::endRepeat,
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(modifier = Modifier.widthIn(max = MaxContentWidth).fillMaxSize()) {
                if (move.isActive) {
                    FavoritesMoveTopBar(onCancel = ::cancelMove, onDone = ::finishMove)
                } else {
                    FavoritesTopBar()
                }
                when (state) {
                    FavoritesUIState.Loading -> FavoritesSkeleton()
                    FavoritesUIState.Empty -> FavoritesEmpty()
                    is FavoritesUIState.Content -> FavoritesList(
                        favorites = displayed,
                        listState = listState,
                        move = move,
                        animationsEnabled = animationsEnabled,
                        scrollToTopRequest = scrollToTopRequest,
                        focusTarget = focusTarget,
                        cardFocus = cardFocus,
                        onBookClick = onBookClick,
                        onRefreshClick = { id -> onEvent(FavoritesUIEvent.CheckAvailability(id)) },
                        onEnterMove = ::enterMove,
                        onMoveAction = ::moveFromAction,
                    )
                }
            }
            announcer.current?.let { announcement ->
                // Invisible node with a polite live region; recreated for each announcement (M13).
                key(announcement.sequence) {
                    val text = stringResource(
                        R.string.favorites_move_announcement,
                        announcement.title,
                        announcement.position,
                        announcement.total,
                    )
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
        }
    }
}

/** Small top bar with the title (a heading). */
@Composable
private fun FavoritesTopBar(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(start = 16.dp, end = 16.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = stringResource(R.string.favorites_title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/**
 * Empty state (favoritos-cuadricula.md, section 6): no button (the Search tab is in the bottom
 * bar).
 */
@Composable
private fun FavoritesEmpty(modifier: Modifier = Modifier) {
    CenteredMessage(
        icon = ImageVector.vectorResource(R.drawable.ic_favorite_border),
        iconTint = MaterialTheme.colorScheme.primary,
        title = stringResource(R.string.favorites_empty_title),
        text = stringResource(R.string.favorites_empty_text),
        modifier = modifier,
    )
}

/**
 * Ideal state (favoritos-cuadricula.md, section 6): count and list of rows. [favorites] is already
 * in the order to paint (the draft in the move mode, the pending one after it, else the state's:
 * ui-models.md, 5c.11, M1).
 */
@Composable
private fun FavoritesList(
    favorites: List<FavoriteUIModel>,
    listState: LazyListState,
    move: FavoritesMoveState,
    animationsEnabled: Boolean,
    scrollToTopRequest: Int,
    focusTarget: FocusTarget?,
    cardFocus: FocusRequester,
    onBookClick: (String) -> Unit,
    onRefreshClick: (String) -> Unit,
    onEnterMove: (String) -> Unit,
    onMoveAction: (id: String, step: MoveStep) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentRequest by rememberUpdatedState(scrollToTopRequest)
    // Only changes after entering the composition move the list (navigation.md, 6.3).
    // Ignored in the move mode (M3).
    LaunchedEffect(listState) {
        snapshotFlow { currentRequest }
            .drop(1)
            .collect { if (!move.isActive) listState.scrollToItem(0) }
    }

    // M4: neighbours glide only in the mode or with a pending order, and not with reduced
    // animations; otherwise adding and removing stay instant (F7).
    val glide = (move.isActive || move.pendingOrder != null) && animationsEnabled

    Column(modifier = modifier.fillMaxWidth()) {
        FavoritesHeader(
            count = favorites.size,
            // No check button in the move mode, so no hint about it.
            showCheckHint = !move.isActive,
        )
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            itemsIndexed(favorites, key = { _, favorite -> favorite.id }) { index, favorite ->
                val id = favorite.id
                // M2: the long press goes on the body layer; the availability button sits above
                // it and keeps its touch. Null when the mode cannot start.
                val canEnter =
                    canEnterMoveMode(favorites.size, move.pendingOrder != null, move.isActive)
                // M12: the TalkBack steps that make sense here; none in the mode or with a pending
                // order.
                val steps = if (canEnter) availableStepsAt(index, favorites.size) else emptySet()
                FavoriteCard(
                    favorite = favorite,
                    // M9: while an order is pending every tap is ignored (and in the mode there are
                    // none).
                    onClick = { if (move.tapsEnabled) onBookClick(id) },
                    onRefreshClick = { if (move.tapsEnabled) onRefreshClick(id) },
                    modifier = Modifier.animateItem(
                        fadeInSpec = null,
                        fadeOutSpec = null,
                        placementSpec = if (glide) tween(MovePlacementMillis) else null,
                    ),
                    bodyFocusRequester = cardFocus.takeIf { focusTarget == FocusTarget.Card(id) },
                    onLongClick = if (canEnter) ({ onEnterMove(id) }) else null,
                    moveMode = move.isActive,
                    marked = move.movingId == id,
                    moveSteps = steps,
                    onMoveStep = { step -> onMoveAction(id, step) },
                )
            }
        }
    }
}

/** Count of favorites and, with [showCheckHint], how to check availability with the row icon. */
@Composable
private fun FavoritesHeader(count: Int, showCheckHint: Boolean, modifier: Modifier = Modifier) {
    val countText = pluralStringResource(R.plurals.favorites_count, count, count)
    // The hint is formatted with a marker to know where the icon goes.
    val hint = stringResource(R.string.favorites_check_hint, IconMarker)
    val iconSpoken = stringResource(R.string.favorites_check_hint_icon)
    val text = buildAnnotatedString {
        append(countText)
        if (showCheckHint) {
            append(" · ")
            append(hint.substringBefore(IconMarker))
            appendInlineContent(IconMarker, iconSpoken)
            append(hint.substringAfter(IconMarker))
        }
    }
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    // In sp, so the icon grows with the font size.
    val icon = InlineTextContent(Placeholder(16.sp, 16.sp, PlaceholderVerticalAlign.TextCenter)) {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_refresh),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            tint = color,
        )
    }
    Text(
        text = text,
        modifier = modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 8.dp),
        inlineContent = mapOf(IconMarker to icon),
        style = MaterialTheme.typography.bodyMedium,
        color = color,
    )
}

/** Placeholder of the icon inside the check hint. */
private const val IconMarker = "[check]"

/**
 * M6: brings the card [id] fully into view with [marginPx] (animated after a tap). If it is not
 * among the visible items (to the first or the last position of a long list), jumps to it.
 */
private suspend fun LazyListState.keepVisible(
    id: String,
    order: List<String>,
    marginPx: Float,
    animate: Boolean,
) {
    val info = layoutInfo
    val item = info.visibleItemsInfo.firstOrNull { it.key == id }
    if (item == null) {
        scrollToItem(order.indexOf(id).coerceAtLeast(0))
        return
    }
    val delta = keepVisibleDelta(
        itemTop = item.offset.toFloat(),
        itemBottom = (item.offset + item.size).toFloat(),
        viewportStart = 0f,
        viewportEnd = info.viewportSize.height.toFloat(),
        marginPx = marginPx,
    )
    if (delta == 0f) return
    if (animate) animateScrollBy(delta) else scrollBy(delta)
}

/** M6: a request to bring the marked card into view; [sequence] makes each one different. */
private data class KeepVisibleRequest(val sequence: Int, val animate: Boolean)

// Values of ui-models.md, 5c.11.
private val KeepVisibleMargin = 16.dp
private const val MovePlacementMillis = 100
