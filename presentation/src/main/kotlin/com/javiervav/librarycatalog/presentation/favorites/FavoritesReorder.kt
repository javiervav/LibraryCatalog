package com.javiervav.librarycatalog.presentation.favorites

/**
 * Pure rules about the pending order of the Favorites screen (ui-models.md, 5c.8 rules 8 and 11,
 * kept by 5c.11). No Compose types.
 */

/**
 * Rule 11: taps on every card (open the detail, refresh, heart / remove) are ignored while the move
 * mode is active and while an order is still pending.
 */
internal fun tapsEnabled(isMoveModeActive: Boolean, hasPendingOrder: Boolean): Boolean =
    !isMoveModeActive && !hasPendingOrder

/**
 * Rule 8: the pending order is over when the ids of the state already are in that order, that is,
 * when the database has emitted it.
 */
internal fun pendingOrderReached(favorites: List<FavoriteUIModel>, pendingOrder: List<String>): Boolean =
    favorites.map { it.id } == favorites.arrangedBy(pendingOrder).map { it.id }
