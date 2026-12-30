package com.javiervav.librarycatalog.data.model

/** Raw data of an OPAC detail page (opac-detail.pl), before any filtering or normalisation. */
internal data class BookDetailDto(
    val biblionumber: String,
    val title: String,
    val authors: List<String>,
    /** Publication date as the OPAC gives it in COinS, with ISBD punctuation (e.g. ", 2020"). */
    val rawDate: String?,
    val publisher: String?,
    val isbns: List<String>,
    val summary: String?,
    /** Every copy of the record, from any library. Filtering is a later step. */
    val items: List<ItemDto>,
    /** True if div#bookcover contains an element [id=local-thumbnail-preview] (span or div). */
    val hasLocalCoverSlot: Boolean,
    /** Authors of the author line linked by authority number; unique, in page order. */
    val linkedAuthors: List<AuthorDto>,
    /** Text of every subject link, in page order, repeated ones included. */
    val subjects: List<String>,
)
