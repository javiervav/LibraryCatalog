package com.javiervav.librarycatalog.data.model

internal data class SearchResultDto(
    val biblionumber: String,
    val title: String,
    val authors: List<String>,
    /** Publication date as the OPAC gives it in COinS, with ISBD punctuation (e.g. ", 2005"). */
    val rawDate: String?,
    val availableAtTargetLibrary: Boolean,
    /** Raw `class` attribute of span[id^=qlees-thumbnail] inside the row, or null. Not validated. */
    val coverSlotIsbn: String?,
)
