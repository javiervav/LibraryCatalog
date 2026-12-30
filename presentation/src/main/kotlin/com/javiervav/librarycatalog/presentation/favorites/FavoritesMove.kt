package com.javiervav.librarycatalog.presentation.favorites

/**
 * Pure rules of the Favorites move mode (ui-models.md, 5c.11, ADR-056). Only Kotlin types: the
 * screen glues them to the buttons, the scroll and the announcements.
 */

/** One step of the move mode or of a TalkBack action (design M1). */
internal enum class MoveStep { TOP, UP, DOWN, BOTTOM }

/**
 * [this] with [id] moved [delta] positions (negative = up), clamped to the list.
 * Unchanged if [id] is missing or already at the limit.
 */
internal fun List<String>.movedBy(id: String, delta: Int): List<String> {
    val from = indexOf(id)
    if (from < 0) return this
    return movedTo(id, from + delta)
}

/** [this] with [id] at [index] (clamped). Unchanged if [id] is missing or already there. */
internal fun List<String>.movedTo(id: String, index: Int): List<String> {
    val from = indexOf(id)
    if (from < 0) return this
    val to = index.coerceIn(0, lastIndex)
    if (to == from) return this
    return toMutableList().also {
        it.removeAt(from)
        it.add(to, id)
    }
}

/** TOP = movedTo(0), UP = movedBy(-1), DOWN = movedBy(+1), BOTTOM = movedTo(lastIndex). */
internal fun List<String>.moved(id: String, step: MoveStep): List<String> = when (step) {
    MoveStep.TOP -> movedTo(id, 0)
    MoveStep.UP -> movedBy(id, -1)
    MoveStep.DOWN -> movedBy(id, 1)
    MoveStep.BOTTOM -> movedTo(id, lastIndex)
}

/**
 * Steps that change the order of [id] in [order]: none of TOP/UP at the top, none of DOWN/BOTTOM
 * at the bottom, none at all if [id] is missing.
 */
internal fun availableSteps(order: List<String>, id: String): Set<MoveStep> =
    availableStepsAt(order.indexOf(id), order.size)

/** [availableSteps] of the card at [index] of a list of [size], without looking for it. */
internal fun availableStepsAt(index: Int, size: Int): Set<MoveStep> = buildSet {
    if (index !in 0 until size) return@buildSet
    if (index > 0) {
        add(MoveStep.TOP)
        add(MoveStep.UP)
    }
    if (index < size - 1) {
        add(MoveStep.DOWN)
        add(MoveStep.BOTTOM)
    }
}

/** Whether the move mode can start: 2 or more favorites, no pending order and no mode on. */
internal fun canEnterMoveMode(favoritesCount: Int, hasPendingOrder: Boolean, inMoveMode: Boolean): Boolean =
    favoritesCount >= 2 && !hasPendingOrder && !inMoveMode

private const val FIRST_REPEAT_MILLIS = 400L
private const val SLOW_REPEAT_MILLIS = 333L
private const val SLOW_REPEAT_UNTIL_MILLIS = 1_000L
private const val FAST_REPEAT_MILLIS = 125L

/**
 * Hold to repeat (design M1; Minor values, tuned on the device): delay before the next repeat
 * for a button held for [heldMillis]. 400 - heldMillis before the first repeat; 333 until 1000 ms
 * held (about 3 per second); 125 afterwards (about 8 per second).
 */
internal fun nextRepeatDelayMillis(heldMillis: Long): Long = when {
    heldMillis < FIRST_REPEAT_MILLIS -> FIRST_REPEAT_MILLIS - heldMillis.coerceAtLeast(0L)
    heldMillis < SLOW_REPEAT_UNTIL_MILLIS -> SLOW_REPEAT_MILLIS
    else -> FAST_REPEAT_MILLIS
}

/**
 * Scroll in px that brings the marked card fully inside the viewport with [marginPx]: 0 if it
 * already is; negative = scroll up; positive = scroll down. A card taller than the viewport is
 * aligned to its top edge.
 */
internal fun keepVisibleDelta(
    itemTop: Float,
    itemBottom: Float,
    viewportStart: Float,
    viewportEnd: Float,
    marginPx: Float,
): Float {
    val top = viewportStart + marginPx
    val bottom = viewportEnd - marginPx
    return when {
        itemBottom - itemTop > viewportEnd - viewportStart -> itemTop - top
        itemTop < top -> itemTop - top
        itemBottom > bottom -> itemBottom - bottom
        else -> 0f
    }
}

/** Whether to announce the position now: on every single step; while repeating, at most once per [intervalMillis] and once on release. */
internal fun shouldAnnounceMove(
    repeating: Boolean,
    released: Boolean,
    millisSinceLastAnnouncement: Long,
    intervalMillis: Long = 1_000,
): Boolean = !repeating || released || millisSinceLastAnnouncement >= intervalMillis
