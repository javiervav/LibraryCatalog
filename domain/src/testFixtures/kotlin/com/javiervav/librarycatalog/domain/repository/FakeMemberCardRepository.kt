package com.javiervav.librarycatalog.domain.repository

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.MemberCardError
import com.javiervav.librarycatalog.domain.model.MemberCardId
import com.javiervav.librarycatalog.domain.model.MemberCardModel
import com.javiervav.librarycatalog.domain.model.MemberCardRules
import com.javiervav.librarycatalog.domain.model.PreparedImageModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Fake repository for tests. Set [cards] to emit a new list.
 *
 * [addCard] applies the MAX_CARDS limit and assigns ids "card-1", "card-2"... in order of
 * addition; the new card's image path is the prepared path. [replaceImage] swaps the image
 * path for the source URI text. Configure [prepareImageResult], [addCardFailure] and
 * [replaceImageFailure] to force results (an unset failure means the normal behaviour).
 */
class FakeMemberCardRepository : MemberCardRepository {
    val cards = MutableStateFlow<List<MemberCardModel>>(emptyList())

    /** Stored raw; [getLastShownCardId] returns null if the card is no longer in [cards]. */
    var lastShownCardId: MemberCardId? = null

    var prepareImageResult: Outcome<PreparedImageModel, MemberCardError> =
        Outcome.Success(PreparedImageModel("/prepared/image"))
    var addCardFailure: MemberCardError? = null
    var replaceImageFailure: MemberCardError? = null

    private var addedCount = 0

    private val _prepareImageCalls = mutableListOf<String>()
    val prepareImageCalls: List<String> get() = _prepareImageCalls

    private val _addCardCalls = mutableListOf<Pair<String, PreparedImageModel>>()
    val addCardCalls: List<Pair<String, PreparedImageModel>> get() = _addCardCalls

    private val _renameCalls = mutableListOf<Pair<MemberCardId, String>>()
    val renameCalls: List<Pair<MemberCardId, String>> get() = _renameCalls

    private val _replaceImageCalls = mutableListOf<Pair<MemberCardId, String>>()
    val replaceImageCalls: List<Pair<MemberCardId, String>> get() = _replaceImageCalls

    private val _deleteCalls = mutableListOf<MemberCardId>()
    val deleteCalls: List<MemberCardId> get() = _deleteCalls

    private val _setLastShownCalls = mutableListOf<MemberCardId>()
    val setLastShownCalls: List<MemberCardId> get() = _setLastShownCalls

    override fun observeCards(): Flow<List<MemberCardModel>> = cards

    override suspend fun getLastShownCardId(): MemberCardId? =
        lastShownCardId?.takeIf { id -> cards.value.any { it.id == id } }

    override suspend fun setLastShownCard(id: MemberCardId) {
        _setLastShownCalls += id
        if (cards.value.any { it.id == id }) lastShownCardId = id
    }

    override suspend fun prepareImage(sourceUri: String): Outcome<PreparedImageModel, MemberCardError> {
        _prepareImageCalls += sourceUri
        return prepareImageResult
    }

    override suspend fun addCard(name: String, image: PreparedImageModel): Outcome<MemberCardId, MemberCardError> {
        _addCardCalls += name to image
        addCardFailure?.let { return Outcome.Failure(it) }
        if (cards.value.size >= MemberCardRules.MAX_CARDS) return Outcome.Failure(MemberCardError.LimitReached)
        addedCount += 1
        val id = MemberCardId("card-$addedCount")
        cards.value = cards.value + MemberCardModel(id = id, name = name, imagePath = image.path)
        return Outcome.Success(id)
    }

    override suspend fun renameCard(id: MemberCardId, name: String): Outcome<Unit, MemberCardError> {
        _renameCalls += id to name
        val current = cards.value
        if (current.none { it.id == id }) return Outcome.Failure(MemberCardError.NotFound)
        cards.value = current.map { if (it.id == id) it.copy(name = name) else it }
        return Outcome.Success(Unit)
    }

    override suspend fun replaceImage(id: MemberCardId, sourceUri: String): Outcome<Unit, MemberCardError> {
        _replaceImageCalls += id to sourceUri
        val current = cards.value
        if (current.none { it.id == id }) return Outcome.Failure(MemberCardError.NotFound)
        replaceImageFailure?.let { return Outcome.Failure(it) }
        cards.value = current.map { if (it.id == id) it.copy(imagePath = sourceUri) else it }
        return Outcome.Success(Unit)
    }

    override suspend fun deleteCard(id: MemberCardId) {
        _deleteCalls += id
        val current = cards.value
        if (current.any { it.id == id }) cards.value = current.filter { it.id != id }
    }
}
