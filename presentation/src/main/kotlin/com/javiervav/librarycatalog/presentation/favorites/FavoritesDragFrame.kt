package com.javiervav.librarycatalog.presentation.favorites

import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState

/**
 * One frame of a drag: autoscroll near the edges of the viewport, then at most one swap with the
 * adjacent neighbour. The loop that calls it runs once per frame, so after a swap the next
 * frame looks again with the new layout (a card can cross several neighbours, one per frame).
 *
 * Structure inspired by the official AOSP demo `LazyColumnDragAndDropDemo.kt` (androidx, Apache 2.0),
 * as ADR-038 asks: `scrollBy` from a loop, offset compensation and `requestScrollToItem` for the
 * first item. The decisions (which neighbour, how much to scroll) are the pure functions in
 * `FavoritesDragMath.kt`.
 */
internal suspend fun FavoritesReorderState.dragFrame(listState: LazyListState, bandPx: Float, maxPx: Float) {
    val id = draggedId ?: return
    if (!isDragging) return

    // Autoscroll. The list moves under the finger, so the card's offset grows by what was scrolled.
    val before = listState.layoutInfo
    val current = before.visibleItemsInfo.firstOrNull { it.key == id } ?: return
    val top = current.offset + offset
    val delta = autoscrollDelta(
        draggedTop = top,
        draggedBottom = top + current.size,
        viewportStart = 0f,
        viewportEnd = before.viewportSize.height.toFloat(),
        bandPx = bandPx,
        maxPx = maxPx,
    )
    if (delta != 0f) {
        val consumed = listState.scrollBy(delta)
        if (!isDragging) return
        dragBy(consumed)
    }

    // Swap with the adjacent neighbour whose centre the card has crossed.
    val order = provisionalOrder ?: return
    val info = listState.layoutInfo
    val visible = info.visibleItemsInfo
    if (!layoutMatchesOrder(visible.map { it.key as String }, order)) return
    val bounds = visible.map { DragItemBounds(it.key as String, it.offset.toFloat(), (it.offset + it.size).toFloat()) }
    val dragged = bounds.firstOrNull { it.id == id } ?: return
    val draggedTop = dragged.top + offset
    val draggedBottom = dragged.bottom + offset
    val down = swapTarget(id, draggedTop, draggedBottom, movingDown = true, visible = bounds)
    val targetId = down ?: swapTarget(id, draggedTop, draggedBottom, movingDown = false, visible = bounds) ?: return
    val movingDown = down != null
    val target = bounds.first { it.id == targetId }
    val newTop = layoutTopAfterSwap(dragged, target, info.mainAxisItemSpacing.toFloat(), movingDown)

    val draggedIndex = visible.first { it.key == id }.index
    val targetIndex = visible.first { it.key == targetId }.index
    if (shouldPinScroll(listState.firstVisibleItemIndex, draggedIndex, targetIndex)) {
        listState.requestScrollToItem(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset)
    }
    applySwap(swapped(order, id, targetId), offsetAfterSwap(offset, dragged.top, newTop))
}
