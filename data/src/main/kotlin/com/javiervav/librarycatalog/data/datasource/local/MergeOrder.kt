package com.javiervav.librarycatalog.data.datasource.local

/**
 * Final order, top first: saved ids missing from [requested] first (current order), then the
 * ids of [requested] that are saved, in the requested order. Unknown ids are ignored;
 * a repeated id counts once (first occurrence). Pure.
 */
internal fun mergeOrder(current: List<String>, requested: List<String>): List<String> {
    val saved = current.toSet()
    val requestedSaved = requested.filter { it in saved }.distinct()
    val requestedSet = requestedSaved.toSet()
    return current.filterNot { it in requestedSet } + requestedSaved
}
