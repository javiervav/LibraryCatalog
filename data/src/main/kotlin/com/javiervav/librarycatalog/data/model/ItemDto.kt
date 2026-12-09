package com.javiervav.librarycatalog.data.model

/** Raw data of one copy (row of `table#holdingst`). */
internal data class ItemDto(
    /** Visible name of the home library (first `td.location span`). */
    val homeLibrary: String,
    /** `span.shelvingloc`, e.g. "Sala préstamo". */
    val shelvingLocation: String?,
    /** `td.call_no`. */
    val callNumber: String?,
    /** schema.org availability token from `link[property=availability]`: "InStock" or "OutOfStock". */
    val availability: String?,
    /** CSS class of `span.item-status` besides `item-status`: "available", "checkedout", ... */
    val statusClass: String?,
    /** Visible text of `span.item-status` (language dependent). */
    val statusLabel: String?,
    /** Visible text of `td.date_due` (e.g. "05/12/2026"), or null if the copy has none. */
    val dueDate: String?,
)
