package com.javiervav.librarycatalog.presentation.favorites

/** One visible item as the drag sees it: viewport coordinates in px. */
internal data class DragItemBounds(val id: String, val top: Float, val bottom: Float)

/**
 * Id of the neighbour to swap with, or null: the nearest visible item in the direction of
 * movement whose centre the dragged card's centre has crossed (design 12.2).
 *
 * [visible] is in display order and holds the dragged item at its layout position (without the
 * drag offset); [draggedTop] and [draggedBottom] include the drag offset. The centre is crossed
 * only when it is strictly past the neighbour's centre: equal centres do not swap. Returns null
 * if the dragged item is not in [visible] or has no neighbour in the direction of movement.
 */
internal fun swapTarget(
    draggedId: String,
    draggedTop: Float,
    draggedBottom: Float,
    movingDown: Boolean,
    visible: List<DragItemBounds>,
): String? {
    val draggedIndex = visible.indexOfFirst { it.id == draggedId }
    if (draggedIndex < 0) return null
    val neighbour = visible.getOrNull(if (movingDown) draggedIndex + 1 else draggedIndex - 1) ?: return null
    val draggedCentre = (draggedTop + draggedBottom) / 2f
    val neighbourCentre = (neighbour.top + neighbour.bottom) / 2f
    val crossed = if (movingDown) draggedCentre > neighbourCentre else draggedCentre < neighbourCentre
    return if (crossed) neighbour.id else null
}

/**
 * Autoscroll per frame in px, negative = up. 0 when no edge of the dragged card is inside
 * a band of [bandPx] at the top or bottom of the viewport; grows linearly up to [maxPx]
 * at the edge (design 12.2: about 72 dp, faster the closer to the edge).
 *
 * The top edge of the card is measured against [viewportStart] and the bottom edge against
 * [viewportEnd]. A card past the viewport edge gets [maxPx]. If both edges are inside their
 * bands (a card taller than the viewport), the edge closest to its viewport edge wins; on an
 * exact tie the result is 0.
 */
internal fun autoscrollDelta(
    draggedTop: Float,
    draggedBottom: Float,
    viewportStart: Float,
    viewportEnd: Float,
    bandPx: Float,
    maxPx: Float,
): Float {
    if (bandPx <= 0f || maxPx <= 0f) return 0f
    val topDistance = draggedTop - viewportStart
    val bottomDistance = viewportEnd - draggedBottom
    val topActive = topDistance < bandPx
    val bottomActive = bottomDistance < bandPx
    fun speed(distance: Float) = maxPx * ((bandPx - distance) / bandPx).coerceIn(0f, 1f)
    return when {
        topActive && bottomActive -> when {
            topDistance < bottomDistance -> -speed(topDistance)
            bottomDistance < topDistance -> speed(bottomDistance)
            else -> 0f
        }
        topActive -> -speed(topDistance)
        bottomActive -> speed(bottomDistance)
        else -> 0f
    }
}
