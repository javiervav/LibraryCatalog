package com.javiervav.librarycatalog.data.datasource.local

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * A saved member card (ADR-041). [imageFile] is only the file name inside the cards directory,
 * never a path. [position] is `MAX + 1` on insert: order of addition, ascending.
 */
@Entity(tableName = "member_cards")
internal data class MemberCardEntity(
    @PrimaryKey val id: String,
    val name: String,
    val imageFile: String,
    val position: Long,
)

/**
 * The single row that remembers the last card shown. No foreign key: an id that is no longer in
 * `member_cards` is read as null.
 */
@Entity(tableName = "last_shown_member_card")
internal data class LastShownMemberCardEntity(
    @PrimaryKey val key: Int = LAST_SHOWN_KEY,
    val cardId: String?,
) {
    companion object {
        const val LAST_SHOWN_KEY = 1
    }
}
