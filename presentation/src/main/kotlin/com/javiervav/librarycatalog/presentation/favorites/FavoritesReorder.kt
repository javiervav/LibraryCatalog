package com.javiervav.librarycatalog.presentation.favorites

/**
 * Pure rules of the reorder gesture on the Favorites screen (ui-models.md, 5c.8). No Compose types:
 * the screen only glues them to the gesture and to the lazy list.
 */

/**
 * Whether the card [cardId] may start (or keep) a drag: only with two or more favorites, never
 * while an order is still pending (a second drag would be compared against a list the database has
 * not emitted yet), and never while another card is being dragged or settling (rules 2 and 11).
 */
internal fun canDrag(
    favoritesCount: Int,
    hasPendingOrder: Boolean,
    draggedId: String?,
    cardId: String,
): Boolean = favoritesCount >= 2 && !hasPendingOrder && (draggedId == null || draggedId == cardId)

/**
 * Rule 11: taps on every card (open the detail, refresh, heart / remove) are ignored while a drag
 * is active (finger down or settling) and while an order is still pending.
 */
internal fun tapsEnabled(isDragActive: Boolean, hasPendingOrder: Boolean): Boolean =
    !isDragActive && !hasPendingOrder

/**
 * Rule 8: the pending order is over when the ids of the state already are in that order, that is,
 * when the database has emitted it.
 */
internal fun pendingOrderReached(favorites: List<FavoriteUIModel>, pendingOrder: List<String>): Boolean =
    favorites.map { it.id } == favorites.arrangedBy(pendingOrder).map { it.id }

/** [order] with the positions of [idA] and [idB] exchanged; unchanged if either is missing. */
internal fun swapped(order: List<String>, idA: String, idB: String): List<String> {
    val a = order.indexOf(idA)
    val b = order.indexOf(idB)
    if (a < 0 || b < 0) return order
    return order.toMutableList().also {
        it[a] = idB
        it[b] = idA
    }
}

/**
 * Whether the ids of the visible items are a run of consecutive ids of [order], in the same
 * order. False right after a swap, until the list has laid out the new order: the drag does not
 * look for another swap with stale bounds.
 */
internal fun layoutMatchesOrder(visibleIds: List<String>, order: List<String>): Boolean {
    if (visibleIds.isEmpty()) return false
    val start = order.indexOf(visibleIds.first())
    if (start < 0 || start + visibleIds.size > order.size) return false
    return order.subList(start, start + visibleIds.size) == visibleIds
}

/**
 * Layout top (px) of the dragged item once it has swapped with [neighbour] and the list has laid
 * out the new order, assuming the items before the pair do not move. [spacing] is the gap between
 * items. Moving down the neighbour takes the dragged item's slot; moving up the dragged item takes
 * the neighbour's.
 */
internal fun layoutTopAfterSwap(
    dragged: DragItemBounds,
    neighbour: DragItemBounds,
    spacing: Float,
    movingDown: Boolean,
): Float = if (movingDown) dragged.top + (neighbour.bottom - neighbour.top) + spacing else neighbour.top

/** Drag offset that keeps the dragged card where it is on screen after its layout top changed. */
internal fun offsetAfterSwap(offset: Float, oldLayoutTop: Float, newLayoutTop: Float): Float =
    offset + oldLayoutTop - newLayoutTop

/**
 * AOSP demo rule (ADR-038): when the swap involves the first visible item, the list must be
 * pinned to its current scroll position, or it follows the moved item's key and jumps.
 */
internal fun shouldPinScroll(firstVisibleIndex: Int, draggedIndex: Int, targetIndex: Int): Boolean =
    firstVisibleIndex == draggedIndex || firstVisibleIndex == targetIndex
