package com.javiervav.librarycatalog.data.datasource.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** In-memory fake: enforces the limit like the DAO transaction and keeps the order of addition. */
internal class FakeMemberCardsLocalDataSource : MemberCardsLocalDataSource {
    private val state = MutableStateFlow<List<MemberCardEntity>>(emptyList())
    private var lastShown: String? = null

    val stored: List<MemberCardEntity> get() = state.value

    override fun observeAll(): Flow<List<MemberCardEntity>> = state

    override suspend fun insertIfBelowLimit(id: String, name: String, imageFile: String, maxCards: Int): Boolean {
        if (state.value.size >= maxCards) return false
        val position = (state.value.maxOfOrNull { it.position } ?: 0L) + 1
        state.value = state.value + MemberCardEntity(id, name, imageFile, position)
        return true
    }

    override suspend fun rename(id: String, name: String): Boolean {
        if (state.value.none { it.id == id }) return false
        state.value = state.value.map { if (it.id == id) it.copy(name = name) else it }
        return true
    }

    override suspend fun replaceImageFile(id: String, imageFile: String): String? {
        val previous = state.value.firstOrNull { it.id == id }?.imageFile ?: return null
        state.value = state.value.map { if (it.id == id) it.copy(imageFile = imageFile) else it }
        return previous
    }

    override suspend fun delete(id: String): String? {
        val previous = state.value.firstOrNull { it.id == id }?.imageFile ?: return null
        state.value = state.value.filterNot { it.id == id }
        return previous
    }

    override suspend fun imageFiles(): Set<String> = state.value.map { it.imageFile }.toSet()

    override suspend fun lastShownId(): String? = lastShown?.takeIf { id -> state.value.any { it.id == id } }

    override suspend fun setLastShownId(id: String) {
        lastShown = id
    }
}
