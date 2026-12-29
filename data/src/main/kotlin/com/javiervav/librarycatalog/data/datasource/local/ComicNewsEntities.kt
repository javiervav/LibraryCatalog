package com.javiervav.librarycatalog.data.datasource.local

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/** A comic the app already knows about (ADR-062). Rows are never deleted. */
@Entity(tableName = "known_comics")
internal data class KnownComicEntity(
    @PrimaryKey val biblionumber: String,
    val seen: Boolean,
)

/**
 * The single row with the state of the daily check. [lastCheckDay] is `LocalDate.toEpochDay()`;
 * [lastTotal] is the size of the list in the last check, or null if it failed or never ran.
 */
@Entity(tableName = "comic_news_state")
internal data class ComicNewsStateEntity(
    @PrimaryKey val id: Int = STATE_ID,
    val baselineDone: Boolean = false,
    val lastCheckDay: Long? = null,
    val lastTotal: Int? = null,
) {
    companion object {
        const val STATE_ID = 0
    }
}
