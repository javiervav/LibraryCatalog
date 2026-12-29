package com.javiervav.librarycatalog.domain.repository

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.ComicNewsError
import com.javiervav.librarycatalog.domain.model.ComicNewsPageModel
import com.javiervav.librarycatalog.domain.model.ComicNewsStatusModel
import kotlinx.coroutines.flow.Flow

/** Single entry point to the comic news list. Implemented in :data. */
interface ComicNewsRepository {
    fun observeStatus(): Flow<ComicNewsStatusModel>

    /**
     * At most one request per calendar day (ADR-061). Success without any request if today's
     * check is already done or the switch is off. The caller ignores the failure.
     */
    suspend fun checkForNews(): Outcome<Unit, ComicNewsError>

    /** page is 0-based. One request. */
    suspend fun getPage(page: Int): Outcome<ComicNewsPageModel, ComicNewsError>

    /** Everything unseen becomes seen; it stays "new" until the next app launch. Idempotent. */
    suspend fun markAllSeen()
}
