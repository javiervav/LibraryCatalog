package com.javiervav.librarycatalog.presentation.favorites

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * UI-element state of the reorder drag (ADR-039): the dragged card, its vertical offset, the
 * provisional order while dragging and the pending order after dropping. It lives in `remember`
 * (never `rememberSaveable`, never in the UIState), so leaving the composition (rotation, tab
 * change) discards it without saving anything.
 *
 * Life of a drag: [start] -> [dragBy] / [applySwap] -> [release] (drop) or [cancel] -> after the
 * drop animation, [finishSettle]. While the dropped card settles, [draggedId] is still set.
 */
internal class FavoritesReorderState {
    /** Card being dragged, also while it settles into its slot after the drop. */
    var draggedId by mutableStateOf<String?>(null)
        private set

    /** Vertical displacement of the dragged card from its slot in the list, in px. */
    var offset by mutableFloatStateOf(0f)
        private set

    /** 1 while the card is lifted, going down to 0 while it settles after the drop. */
    var lift by mutableFloatStateOf(0f)
        private set

    /** False with "reduce animations" (read at the start of each drag): no scale and no shadow. */
    var liftEffects by mutableStateOf(true)
        private set

    /** True after the drop, while the card settles. */
    var released by mutableStateOf(false)
        private set

    /** Order shown while dragging. */
    var provisionalOrder by mutableStateOf<List<String>?>(null)
        private set

    /** Order sent on drop, shown until the UIState has it (rule 8). */
    var pendingOrder by mutableStateOf<List<String>?>(null)
        private set

    private var initialOrder: List<String> = emptyList()

    /** A drag is on, including the settle after the drop: taps are ignored (rule 11). */
    val isDragActive: Boolean get() = draggedId != null

    /** Rule 11: false during a drag, its settle and while an order is pending. */
    val tapsEnabled: Boolean get() = tapsEnabled(isDragActive, pendingOrder != null)

    /** The finger is still down. */
    val isDragging: Boolean get() = draggedId != null && !released

    /** Order to paint: the provisional one, else the pending one, else null (the UIState's). */
    val displayOrder: List<String>? get() = provisionalOrder ?: pendingOrder

    /** Starts dragging [id] from [currentOrder] (the ids as painted). Ignored if one is active. */
    fun start(id: String, currentOrder: List<String>, liftEffects: Boolean): Boolean {
        if (draggedId != null || id !in currentOrder) return false
        draggedId = id
        initialOrder = currentOrder
        provisionalOrder = currentOrder
        offset = 0f
        lift = 1f
        released = false
        this.liftEffects = liftEffects
        return true
    }

    fun dragBy(deltaY: Float) {
        if (isDragging) offset += deltaY
    }

    /** A swap happened: new provisional order and the offset that keeps the card under the finger. */
    fun applySwap(newOrder: List<String>, newOffset: Float) {
        if (!isDragging) return
        provisionalOrder = newOrder
        offset = newOffset
    }

    /**
     * Drop (rule 6). Returns the order to send, or null if it is the original one (nothing to
     * send). The order that is sent stays as the pending one until the UIState reaches it.
     */
    fun release(): List<String>? {
        if (!isDragging) return null
        val order = provisionalOrder
        released = true
        provisionalOrder = null
        if (order == null || order == initialOrder) return null
        pendingOrder = order
        return order
    }

    fun settleTo(value: Float) {
        if (released) lift = value
    }

    /** The dropped card is in its slot: the drag is over. */
    fun finishSettle() {
        if (!released) return
        clearDrag()
    }

    /** Rule 7: discard the drag without sending anything; the previous order comes back. */
    fun cancel() {
        if (draggedId != null) clearDrag()
    }

    /**
     * Rules 8 and 9: reconcile with the list of the UIState. Called when that list changes and
     * when [pendingOrder] is set. A drag is also cancelled if fewer than two favorites are left.
     */
    fun onFavoritesChanged(favorites: List<FavoriteUIModel>) {
        pendingOrder?.let { if (pendingOrderReached(favorites, it)) pendingOrder = null }
        val id = draggedId ?: return
        if (favorites.size < 2 || favorites.none { it.id == id }) cancel()
    }

    private fun clearDrag() {
        draggedId = null
        provisionalOrder = null
        offset = 0f
        lift = 0f
        released = false
    }
}
