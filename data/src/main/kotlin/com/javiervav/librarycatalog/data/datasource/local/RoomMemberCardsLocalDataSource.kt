package com.javiervav.librarycatalog.data.datasource.local

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal class RoomMemberCardsLocalDataSource @Inject constructor(
    private val dao: MemberCardsDao,
) : MemberCardsLocalDataSource {

    override fun observeAll(): Flow<List<MemberCardEntity>> = dao.observeAll()

    override suspend fun insertIfBelowLimit(id: String, name: String, imageFile: String, maxCards: Int): Boolean =
        dao.insertIfBelowLimit(id, name, imageFile, maxCards)

    override suspend fun rename(id: String, name: String): Boolean = dao.updateName(id, name) > 0

    override suspend fun replaceImageFile(id: String, imageFile: String): String? =
        dao.replaceImageFile(id, imageFile)

    override suspend fun delete(id: String): String? = dao.delete(id)

    override suspend fun imageFiles(): Set<String> = dao.imageFiles().toSet()

    override suspend fun lastShownId(): String? = dao.lastShownId()

    override suspend fun setLastShownId(id: String) =
        dao.upsertLastShown(LastShownMemberCardEntity(cardId = id))
}
