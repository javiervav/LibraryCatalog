package com.javiervav.librarycatalog.domain.model

/** Where a copy is: call number and room, without status (ADR-033). */
data class ShelfMarkModel(
    val callNumber: String?,
    val location: String?,
)
