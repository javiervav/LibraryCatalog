package com.javiervav.librarycatalog.presentation.favorites

/**
 * Cards in the order of [ids]: cards whose id is not in [ids] first, in their current order;
 * then the cards of [ids], in that order. Ids with no card are ignored; a repeated id counts
 * once. Same rule as mergeOrder in :data (ADR-037). The models (and their check) are not copied.
 */
internal fun List<FavoriteUIModel>.arrangedBy(ids: List<String>): List<FavoriteUIModel> {
    val byId = associateBy { it.id }
    val requested = ids.distinct().filter { it in byId }
    val requestedSet = requested.toSet()
    return filter { it.id !in requestedSet } + requested.map { byId.getValue(it) }
}
