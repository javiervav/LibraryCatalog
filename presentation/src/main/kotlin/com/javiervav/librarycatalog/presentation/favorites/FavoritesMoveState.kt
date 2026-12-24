package com.javiervav.librarycatalog.presentation.favorites

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue

/**
 * UI-element state of the move mode (ADR-056, ui-models.md 5c.11): the marked card and the draft
 * order. Both survive rotation and process death through [Saver]; they never live in the UIState
 * or the ViewModel. [pendingOrder] (the order sent on "Listo", shown until the UIState has it) is
 * not saved: it is only needed while a write is in flight.
 *
 * Nothing is written while the mode is on: [done] hands back the order to send, once.
 */
internal class FavoritesMoveState(
    movingId: String? = null,
    draftOrder: List<String>? = null,
) {
    /** The marked card, or null outside the mode. */
    var movingId by mutableStateOf(movingId)
        private set

    /** Order shown in the mode, top first. */
    var draftOrder by mutableStateOf(draftOrder)
        private set

    /** Order sent on "Listo", shown until the UIState reaches it (5c.8, rule 8). */
    var pendingOrder by mutableStateOf<List<String>?>(null)
        private set

    val isActive: Boolean get() = movingId != null

    /** Rule 11 of 5c.8 and M9: taps are ignored while an order is pending. */
    val tapsEnabled: Boolean get() = tapsEnabled(isActive, pendingOrder != null)

    /** Order to paint: the draft in the mode, else the pending one, else null (the UIState's). */
    val displayOrder: List<String>? get() = draftOrder ?: pendingOrder

    /** Starts the mode for [id] over [currentOrder] (the ids as painted). Ignored if one is on. */
    fun enter(id: String, currentOrder: List<String>): Boolean {
        if (isActive || pendingOrder != null || id !in currentOrder) return false
        movingId = id
        draftOrder = currentOrder
        return true
    }

    /** Applies [step] to the marked card. Returns whether the order changed. */
    fun step(step: MoveStep): Boolean {
        val id = movingId ?: return false
        val order = draftOrder ?: return false
        val next = order.moved(id, step)
        if (next == order) return false
        draftOrder = next
        return true
    }

    /**
     * "Listo" and back (M7). Leaves the mode. Returns the order to send, or null if it equals
     * [stateOrder] (the ids of the UIState); a returned order also becomes [pendingOrder].
     */
    fun done(stateOrder: List<String>): List<String>? {
        val draft = draftOrder
        clearMode()
        if (draft == null || draft == stateOrder) return null
        pendingOrder = draft
        return draft
    }

    /**
     * M12: a TalkBack action outside the mode. Moves [id] by [step] over [currentOrder] (the ids
     * as painted), sets [pendingOrder] and returns the order to send. Null (nothing changes) if
     * the mode is on, an order is pending, there are fewer than two favorites or the step does
     * not change the order.
     */
    fun moveOutsideMode(id: String, step: MoveStep, currentOrder: List<String>): List<String>? {
        if (!canEnterMoveMode(currentOrder.size, pendingOrder != null, isActive)) return null
        val next = currentOrder.moved(id, step)
        if (next == currentOrder) return null
        pendingOrder = next
        return next
    }

    /** X (M8): discards the draft without sending anything and leaves the mode. */
    fun cancel() = clearMode()

    /**
     * M9 and M10: reconcile with the list of the UIState. Ends [pendingOrder] once reached. Leaves
     * the mode without saving if the marked card is gone or fewer than two favorites are left.
     */
    fun onFavoritesChanged(favorites: List<FavoriteUIModel>) {
        pendingOrder?.let { if (pendingOrderReached(favorites, it)) pendingOrder = null }
        val id = movingId ?: return
        if (favorites.size < 2 || favorites.none { it.id == id }) clearMode()
    }

    private fun clearMode() {
        movingId = null
        draftOrder = null
    }

    companion object {
        /** Saves only [movingId] and [draftOrder] (null for both outside the mode). */
        val Saver: Saver<FavoritesMoveState, Any> = listSaver(
            save = { listOf(it.movingId, it.draftOrder) },
            restore = {
                @Suppress("UNCHECKED_CAST")
                FavoritesMoveState(it[0] as String?, it[1] as List<String>?)
            },
        )
    }
}
