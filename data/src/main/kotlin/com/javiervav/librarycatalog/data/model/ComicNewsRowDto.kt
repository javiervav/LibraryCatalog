package com.javiervav.librarycatalog.data.model

internal data class ComicNewsRowDto(
    val biblionumber: String,
    /** Full text of the title link, responsibility statement included. */
    val title: String,
    val author: String?,
    /** Raw `rft.isbn` values of the row's COinS, as parseCoins gives them. */
    val isbns: List<String>,
    /** True if the row contains a span[id^=local-thumbnail]. */
    val hasLocalCoverSlot: Boolean,
)
