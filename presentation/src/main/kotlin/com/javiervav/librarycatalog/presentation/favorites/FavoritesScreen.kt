package com.javiervav.librarycatalog.presentation.favorites

import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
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
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import android.animation.ValueAnimator
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.zIndex
import androidx.compose.foundation.shape.RoundedCornerShape
import kotlinx.coroutines.isActive
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.search.CenteredMessage
import com.javiervav.librarycatalog.presentation.search.MaxContentWidth
import kotlinx.coroutines.flow.drop

/**
 * Favorites screen with state: gets its [FavoritesViewModel] and collects its state.
 * [scrollToTopRequest] is a counter: the list goes to the top when it changes after the screen
 * entered the composition (navigation.md, 6.3; connected in step F11).
 */
@Composable
fun FavoritesScreen(
    onBookClick: (bookId: String) -> Unit,
    modifier: Modifier = Modifier,
    scrollToTopRequest: Int = 0,
    viewModel: FavoritesViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    FavoritesScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBookClick = onBookClick,
        modifier = modifier,
        scrollToTopRequest = scrollToTopRequest,
    )
}

/**
 * Favorites screen without state: renders every state of the design (favoritos.md, section 3).
 * The announcement and the focus after removing a favorite are UI logic kept here (ui-models.md,
 * 5c.7): they are not part of the UIState.
 */
@Composable
internal fun FavoritesScreen(
    state: FavoritesUIState,
    onEvent: (FavoritesUIEvent) -> Unit,
    onBookClick: (bookId: String) -> Unit,
    modifier: Modifier = Modifier,
    scrollToTopRequest: Int = 0,
) {
    var pendingRemoval by remember { mutableStateOf<PendingRemoval?>(null) }
    var focusTarget by remember { mutableStateOf<FocusTarget?>(null) }
    var removalCount by remember { mutableIntStateOf(0) }
    val titleFocus = remember { FocusRequester() }
    val cardFocus = remember { FocusRequester() }
    val ids = (state as? FavoritesUIState.Content)?.favorites?.map { it.id }.orEmpty()

    // When the list no longer has the removed card: announce it and move the focus.
    LaunchedEffect(state) {
        val pending = pendingRemoval ?: return@LaunchedEffect
        val target = focusTargetAfterRemoval(pending, ids) ?: return@LaunchedEffect
        pendingRemoval = null
        focusTarget = target
        removalCount++
    }
    LaunchedEffect(focusTarget) {
        val target = focusTarget ?: return@LaunchedEffect
        // Wait for the frame in which the target has its focus modifier applied and laid out.
        withFrameNanos { }
        try {
            when (target) {
                FocusTarget.Title -> titleFocus.requestFocus()
                is FocusTarget.Card -> cardFocus.requestFocus()
            }
        } catch (_: IllegalStateException) {
            // The target is not on screen any more: nothing to focus.
        }
        focusTarget = null
    }

    val removedText = stringResource(R.string.favorites_removed_announcement)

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
                FavoritesTopBar(titleFocus = titleFocus)
                when (state) {
                    FavoritesUIState.Loading -> FavoritesSkeleton()
                    FavoritesUIState.Empty -> FavoritesEmpty()
                    is FavoritesUIState.Content -> FavoritesList(
                        favorites = state.favorites,
                        scrollToTopRequest = scrollToTopRequest,
                        focusTarget = focusTarget,
                        cardFocus = cardFocus,
                        onBookClick = onBookClick,
                        onRefreshClick = { id -> onEvent(FavoritesUIEvent.CheckAvailability(id)) },
                        onRemoveClick = { id ->
                            pendingRemoval = PendingRemoval(removedId = id, idsBefore = ids)
                            onEvent(FavoritesUIEvent.Remove(id))
                        },
                        onReorder = { orderedIds -> onEvent(FavoritesUIEvent.Reorder(orderedIds)) },
                    )
                }
            }
            if (removalCount > 0) {
                // Invisible node with a polite live region; recreated for each removal.
                key(removalCount) {
                    Box(
                        Modifier
                            .size(1.dp)
                            .semantics {
                                liveRegion = LiveRegionMode.Polite
                                contentDescription = removedText
                            },
                    )
                }
            }
        }
    }
}

/** Small top bar with the title (a heading that can take the focus when no card is left). */
@Composable
private fun FavoritesTopBar(titleFocus: FocusRequester, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(start = 16.dp, end = 16.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = stringResource(R.string.favorites_title),
            modifier = Modifier
                .focusRequester(titleFocus)
                .focusable()
                .semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/** Design state 3: no button (the Search tab is in the bottom bar). */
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
 * Design state 1: count and list of cards. The order painted is the provisional one while a card
 * is dragged, the pending one after dropping it, and the one of the state otherwise (ui-models.md,
 * 5c.8, rule 1). The drag is UI-element state kept here (ADR-039).
 */
@Composable
private fun FavoritesList(
    favorites: List<FavoriteUIModel>,
    scrollToTopRequest: Int,
    focusTarget: FocusTarget?,
    cardFocus: FocusRequester,
    onBookClick: (String) -> Unit,
    onRefreshClick: (String) -> Unit,
    onRemoveClick: (String) -> Unit,
    onReorder: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    // `remember`, not `rememberSaveable`: leaving the composition (rotation, tab change) cancels
    // the drag without saving anything (rule 7).
    val reorder = remember { FavoritesReorderState() }
    val currentRequest by rememberUpdatedState(scrollToTopRequest)
    // Only changes after entering the composition move the list (navigation.md, 6.3).
    // Ignored during a drag (rule 12).
    LaunchedEffect(listState) {
        snapshotFlow { currentRequest }
            .drop(1)
            .collect { if (!reorder.isDragActive) listState.scrollToItem(0) }
    }

    // Rules 8 and 9: drop the pending order once the state has it (checked also when it is set on
    // drop); cancel if the card vanished or fewer than two favorites are left.
    LaunchedEffect(favorites, reorder.pendingOrder) { reorder.onFavoritesChanged(favorites) }

    val density = LocalDensity.current
    val bandPx = with(density) { AutoscrollBand.toPx() }
    val maxScrollPx = with(density) { AutoscrollMaxPerFrame.toPx() }
    val activeDragId = if (reorder.isDragging) reorder.draggedId else null
    LaunchedEffect(activeDragId) {
        if (activeDragId == null) return@LaunchedEffect
        while (isActive) {
            withFrameNanos { }
            reorder.dragFrame(listState, bandPx, maxScrollPx)
        }
    }
    // The dropped card goes down to its slot (follows the system animation scale by itself).
    val settlingId = if (reorder.released) reorder.draggedId else null
    LaunchedEffect(settlingId) {
        if (settlingId == null) return@LaunchedEffect
        animate(initialValue = 1f, targetValue = 0f, animationSpec = tween(SettleMillis)) { value, _ ->
            reorder.settleTo(value)
        }
        reorder.finishSettle()
    }

    val displayed = remember(favorites, reorder.displayOrder) {
        reorder.displayOrder?.let { favorites.arrangedBy(it) } ?: favorites
    }
    val haptic = LocalHapticFeedback.current
    val currentDisplayedIds by rememberUpdatedState(displayed.map { it.id })
    val currentOnReorder by rememberUpdatedState(onReorder)

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = pluralStringResource(R.plurals.favorites_count, favorites.size, favorites.size),
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(displayed, key = { it.id }) { favorite ->
                val id = favorite.id
                val isDragged = reorder.draggedId == id
                val enabled = canDrag(favorites.size, reorder.pendingOrder != null, reorder.draggedId, id)
                // Rule 3: the long press goes on the body layer; the heart and the refresh icon sit
                // above it and keep their touch. The pointer input is restarted only when `enabled`
                // changes, which for the dragged card does not happen during its drag.
                val dragModifier = Modifier.pointerInput(id, enabled) {
                    if (!enabled) return@pointerInput
                    detectDragGesturesAfterLongPress(
                        onDragStart = {
                            val started = reorder.start(id, currentDisplayedIds, ValueAnimator.areAnimatorsEnabled())
                            if (started) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        onDragEnd = {
                            if (reorder.draggedId == id && reorder.isDragging) {
                                val newOrder = reorder.release()
                                haptic.performHapticFeedback(HapticFeedbackType.GestureEnd)
                                if (newOrder != null) currentOnReorder(newOrder)
                            }
                        },
                        onDragCancel = { if (reorder.draggedId == id && reorder.isDragging) reorder.cancel() },
                        onDrag = { change, dragAmount ->
                            if (reorder.draggedId == id) {
                                change.consume()
                                reorder.dragBy(dragAmount.y)
                            }
                        },
                    )
                }
                // Rule 5: others glide only while dragging or with a pending order; otherwise
                // adding and removing stay instant (F7). The dragged card does not animate its slot.
                val glide = (reorder.isDragActive || reorder.pendingOrder != null) && !isDragged
                val outline = MaterialTheme.colorScheme.outline
                Box(
                    modifier = Modifier
                        .animateItem(
                            fadeInSpec = null,
                            fadeOutSpec = null,
                            placementSpec = if (glide) tween(PlacementMillis) else null,
                        )
                        .then(if (isDragged) Modifier.zIndex(1f).drawBehind { drawSlot(outline) } else Modifier),
                ) {
                    val lift = if (isDragged) reorder.lift else 0f
                    val effects = reorder.liftEffects
                    FavoriteCard(
                        favorite = favorite,
                        // Rule 11: during a drag, its settle and while an order is pending, every tap is ignored.
                        onClick = { if (reorder.tapsEnabled) onBookClick(id) },
                        onRefreshClick = { if (reorder.tapsEnabled) onRefreshClick(id) },
                        onRemoveClick = { if (reorder.tapsEnabled) onRemoveClick(id) },
                        modifier = if (isDragged) {
                            Modifier.graphicsLayer {
                                translationY = reorder.offset * reorder.lift
                                if (effects) {
                                    val scale = 1f + (LiftedScale - 1f) * reorder.lift
                                    scaleX = scale
                                    scaleY = scale
                                    shadowElevation = LiftedElevation.toPx() * reorder.lift
                                    shape = RoundedCornerShape(16.dp)
                                    clip = false
                                }
                            }
                        } else {
                            Modifier
                        },
                        bodyFocusRequester = cardFocus.takeIf { focusTarget == FocusTarget.Card(id) },
                        bodyModifier = dragModifier,
                        liftProgress = lift,
                    )
                }
            }
        }
    }
}

/** The slot of the dragged card: dashed outline border, 16 dp corners, the real height of the card. */
private fun DrawScope.drawSlot(color: Color) {
    val stroke = SlotStroke.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(stroke / 2f, stroke / 2f),
        size = Size(size.width - stroke, size.height - stroke),
        cornerRadius = CornerRadius(16.dp.toPx()),
        style = Stroke(
            width = stroke,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx())),
        ),
    )
}

// Values of ui-models.md, 5c.8 and favoritos.md, 12.2.
private val AutoscrollBand = 72.dp
private val AutoscrollMaxPerFrame = 10.dp
private val LiftedElevation = 6.dp
private val SlotStroke = 2.dp
private const val LiftedScale = 1.03f
private const val PlacementMillis = 180
private const val SettleMillis = 150
