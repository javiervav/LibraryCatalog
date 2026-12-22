package com.javiervav.librarycatalog.data.model

internal data class SearchResultDto(
    val biblionumber: String,
    val title: String,
    val authors: List<String>,
    /** Publication date as the OPAC gives it in COinS, with ISBD punctuation (e.g. ", 2005"). */
    val rawDate: String?,
    val availableAtTargetLibrary: Boolean,
    /**
     * Raw `rft.isbn` values of the row's COinS, in order, as parseCoins gives them (URL-decoded,
     * trimmed, non-blank). Empty if none. No default value (ADR-050).
     */
    val isbns: List<String>,
    /** True if the row (td.bibliocol) contains a span[id^=local-thumbnail]. The class is not read. */
    val hasLocalCoverSlot: Boolean,
)
