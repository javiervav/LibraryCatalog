package com.javiervav.librarycatalog.domain.model

data class ComicNewsStatusModel(
    /** Drives the dot of the bottom bar. */
    val hasUnseen: Boolean,
    /** Unseen books plus the ones seen during this app launch. */
    val newCount: Int,
    /** Books in the list as of the last check, or null if that check failed or never ran. */
    val totalCount: Int?,
)
