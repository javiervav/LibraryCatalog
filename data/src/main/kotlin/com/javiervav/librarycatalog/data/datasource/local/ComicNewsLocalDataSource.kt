package com.javiervav.librarycatalog.data.datasource.local

import kotlinx.coroutines.flow.Flow

/** What the device remembers about the comic news (ADR-062). */
internal interface ComicNewsLocalDataSource {
    fun observeUnseenIds(): Flow<Set<String>>

    fun observeLastTotal(): Flow<Int?>

    suspend fun lastCheckDay(): Long?

    /** One transaction. Without baseline: all ids seen, baseline done. With it: unknown ids unseen. */
    suspend fun recordCheck(ids: List<String>, day: Long)

    /** Clears the total. day = null leaves lastCheckDay unchanged, so the next launch tries again. */
    suspend fun recordFailedCheck(day: Long?)

    /** One transaction. With baseline, unknown ids are stored as unseen. Returns the unseen among [ids]. */
    suspend fun recordPage(ids: List<String>): Set<String>

    suspend fun unseenIds(): Set<String>

    suspend fun markSeen(ids: Set<String>)
}
