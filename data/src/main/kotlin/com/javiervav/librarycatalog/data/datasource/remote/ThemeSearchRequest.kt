package com.javiervav.librarycatalog.data.datasource.remote

import com.javiervav.librarycatalog.domain.model.ChildrenAgeModel
import com.javiervav.librarycatalog.domain.model.ComicAudienceModel
import com.javiervav.librarycatalog.domain.model.YearRangeModel
import java.time.Clock
import java.time.Year

/** The first year a search asks for when the range has no start. */
private const val FIRST_YEAR = 1900

/** Everything a theme list, of comics or for children, sends besides the library. */
internal data class ThemeSearchRequest(
    /** One genre name; two only with an origin. */
    val genres: List<String>,
    /** Values of the "ta" (target audience) index; empty: not sent. */
    val audiences: List<Char>,
    /** Both ends always set. */
    val years: IntRange?,
    val sortBy: String,
    val offset: Int,
    /** Leaves out the works with a call number of the adult comics room. */
    val excludesComicRoom: Boolean,
    /** Only books that can be borrowed, without videos: the children's lists (ADR-076, ADR-077). */
    val loanableBooksOnly: Boolean,
)

/** Call number codes of the adult comics room of González Garcés. */
internal val COMIC_ROOM_CODES = listOf("CE", "CA", "CM", "CU")

/** Null ends become 1900 and the year of [clock]. */
internal fun YearRangeModel.toClosedRange(clock: Clock): IntRange =
    (from ?: FIRST_YEAR)..(to ?: Year.now(clock).value)

/**
 * ADULT -> adult and 0 to 5 (where adult comics are miscatalogued), TEEN -> 14 to 17,
 * CHILDREN -> 6 to 8 and 9 to 13.
 */
internal fun ComicAudienceModel.toTaValues(): List<Char> = when (this) {
    ComicAudienceModel.ADULT -> listOf('e', 'a')
    ComicAudienceModel.TEEN -> listOf('d')
    ComicAudienceModel.CHILDREN -> listOf('b', 'c')
}

/** UP_TO_5 -> 0 to 5, FROM_6_TO_8 -> 6 to 8, FROM_9_TO_13 -> 9 to 13. */
internal fun ChildrenAgeModel.toTaValue(): Char = when (this) {
    ChildrenAgeModel.UP_TO_5 -> 'a'
    ChildrenAgeModel.FROM_6_TO_8 -> 'b'
    ChildrenAgeModel.FROM_9_TO_13 -> 'c'
}
