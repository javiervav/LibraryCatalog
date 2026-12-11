package com.javiervav.librarycatalog.data.datasource.local

import kotlinx.coroutines.flow.Flow

internal interface MemberCardsLocalDataSource {
    /** Order of addition (position ascending). Emits again on every change of member_cards. */
    fun observeAll(): Flow<List<MemberCardEntity>>

    /** One transaction: inserts at the end only if there are fewer than [maxCards]. Returns false otherwise. */
    suspend fun insertIfBelowLimit(id: String, name: String, imageFile: String, maxCards: Int): Boolean

    /** Returns false if the card does not exist. */
    suspend fun rename(id: String, name: String): Boolean

    /** Swaps the file name; returns the previous one, or null if the card does not exist. */
    suspend fun replaceImageFile(id: String, imageFile: String): String?

    /** Returns the deleted card's file name, or null if it did not exist. */
    suspend fun delete(id: String): String?

    suspend fun imageFiles(): Set<String>

    /** Null if none or if the id is no longer in member_cards. */
    suspend fun lastShownId(): String?

    suspend fun setLastShownId(id: String)
}
