package com.javiervav.librarycatalog.data.datasource.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
internal abstract class MemberCardsDao {

    /** Order of addition: position ascending. */
    @Query("SELECT * FROM member_cards ORDER BY position ASC")
    abstract fun observeAll(): Flow<List<MemberCardEntity>>

    @Query("SELECT COUNT(*) FROM member_cards")
    abstract suspend fun count(): Int

    @Query("SELECT COALESCE(MAX(position), 0) FROM member_cards")
    abstract suspend fun maxPosition(): Long

    @Query("SELECT imageFile FROM member_cards WHERE id = :id")
    abstract suspend fun imageFileOf(id: String): String?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun insertCard(card: MemberCardEntity)

    @Query("UPDATE member_cards SET name = :name WHERE id = :id")
    abstract suspend fun updateName(id: String, name: String): Int

    @Query("UPDATE member_cards SET imageFile = :imageFile WHERE id = :id")
    abstract suspend fun updateImageFile(id: String, imageFile: String): Int

    @Query("DELETE FROM member_cards WHERE id = :id")
    abstract suspend fun deleteCard(id: String): Int

    @Query("SELECT imageFile FROM member_cards")
    abstract suspend fun imageFiles(): List<String>

    /** Null if there is no row, the stored id is null, or the id is no longer in member_cards. */
    @Query(
        "SELECT cardId FROM last_shown_member_card " +
            "WHERE `key` = ${LastShownMemberCardEntity.LAST_SHOWN_KEY} " +
            "AND cardId IN (SELECT id FROM member_cards)",
    )
    abstract suspend fun lastShownId(): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsertLastShown(entity: LastShownMemberCardEntity)

    /** Counts and inserts in one transaction (ADR-041): two concurrent saves cannot pass the limit. */
    @Transaction
    open suspend fun insertIfBelowLimit(id: String, name: String, imageFile: String, maxCards: Int): Boolean {
        if (count() >= maxCards) return false
        insertCard(MemberCardEntity(id = id, name = name, imageFile = imageFile, position = maxPosition() + 1))
        return true
    }

    /** Swaps the file name and returns the previous one, or null (nothing written) if the card does not exist. */
    @Transaction
    open suspend fun replaceImageFile(id: String, imageFile: String): String? {
        val previous = imageFileOf(id) ?: return null
        updateImageFile(id, imageFile)
        return previous
    }

    /** Deletes the card and returns its file name, or null if it did not exist. */
    @Transaction
    open suspend fun delete(id: String): String? {
        val previous = imageFileOf(id) ?: return null
        deleteCard(id)
        return previous
    }
}
