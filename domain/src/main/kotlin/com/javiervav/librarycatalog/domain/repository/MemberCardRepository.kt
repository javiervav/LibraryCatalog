package com.javiervav.librarycatalog.domain.repository

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.MemberCardError
import com.javiervav.librarycatalog.domain.model.MemberCardId
import com.javiervav.librarycatalog.domain.model.MemberCardModel
import com.javiervav.librarycatalog.domain.model.PreparedImageModel
import kotlinx.coroutines.flow.Flow

interface MemberCardRepository {
    /** Order of addition, oldest first. Emits the full list again on every change. */
    fun observeCards(): Flow<List<MemberCardModel>>

    /** The last card shown (ADR-041, point 4), or null if none or no longer saved. */
    suspend fun getLastShownCardId(): MemberCardId?

    /** Remembers the card shown. Does not make observeCards emit. Unknown id: no effect. */
    suspend fun setLastShownCard(id: MemberCardId)

    /**
     * Copies [sourceUri] (content URI as text, ADR-042) into private storage, validates it and
     * reduces it if over the limits (ADR-043). Deletes any previous prepared image. Main-safe.
     * Failure: ImageUnreadable or StorageFailed.
     */
    suspend fun prepareImage(sourceUri: String): Outcome<PreparedImageModel, MemberCardError>

    /**
     * Saves a new card at the end, in one transaction with the MAX_CARDS check (ADR-041,
     * point 3). [name] is already normalized. On any failure nothing is saved and the
     * prepared file is deleted.
     * Failure: LimitReached, StorageFailed, or ImageUnreadable if [image] no longer exists.
     */
    suspend fun addCard(name: String, image: PreparedImageModel): Outcome<MemberCardId, MemberCardError>

    /** [name] is already normalized. Failure: NotFound. */
    suspend fun renameCard(id: MemberCardId, name: String): Outcome<Unit, MemberCardError>

    /**
     * Prepares [sourceUri] (as prepareImage) and swaps the card's image, keeping name and
     * position (design, state 5). The old file is deleted after the swap.
     * Failure: ImageUnreadable, StorageFailed or NotFound; the card does not change.
     */
    suspend fun replaceImage(id: MemberCardId, sourceUri: String): Outcome<Unit, MemberCardError>

    /** Idempotent: deleting a missing card does nothing. Deletes the row and then its file. */
    suspend fun deleteCard(id: MemberCardId)
}
