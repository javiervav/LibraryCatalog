package com.javiervav.librarycatalog.data.datasource.local

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class RoomComicNewsLocalDataSource @Inject constructor(
    private val dao: ComicNewsDao,
) : ComicNewsLocalDataSource {

    override fun observeUnseenIds(): Flow<Set<String>> = dao.observeUnseenIds().map { it.toSet() }

    override fun observeLastTotal(): Flow<Int?> = dao.observeState().map { it?.lastTotal }

    override suspend fun lastCheckDay(): Long? = dao.state()?.lastCheckDay

    override suspend fun recordCheck(ids: List<String>, day: Long) = dao.recordCheck(ids, day)

    override suspend fun recordFailedCheck(day: Long?) = dao.recordFailedCheck(day)

    override suspend fun recordPage(ids: List<String>): Set<String> = dao.recordPage(ids)

    override suspend fun unseenIds(): Set<String> = dao.unseenIds().toSet()

    override suspend fun markSeen(ids: Set<String>) = dao.markAllAsSeen(ids)
}
