package com.javiervav.librarycatalog.domain.repository

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.ComicNewsError
import com.javiervav.librarycatalog.domain.model.ComicNewsPageModel
import com.javiervav.librarycatalog.domain.model.ComicNewsStatusModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** Fake repository for tests. Set [status] to emit a new status. */
class FakeComicNewsRepository : ComicNewsRepository {
    val status = MutableStateFlow(
        ComicNewsStatusModel(hasUnseen = false, newCount = 0, totalCount = null),
    )

    var checkForNewsResult: Outcome<Unit, ComicNewsError> = Outcome.Success(Unit)

    var pageResult: Outcome<ComicNewsPageModel, ComicNewsError> =
        Outcome.Success(ComicNewsPageModel(books = emptyList(), hasMore = false))

    var checkForNewsCalls: Int = 0
        private set

    private val _pageCalls = mutableListOf<Int>()
    val pageCalls: List<Int> get() = _pageCalls

    var markAllSeenCalls: Int = 0
        private set

    override fun observeStatus(): Flow<ComicNewsStatusModel> = status

    override suspend fun checkForNews(): Outcome<Unit, ComicNewsError> {
        checkForNewsCalls++
        return checkForNewsResult
    }

    override suspend fun getPage(page: Int): Outcome<ComicNewsPageModel, ComicNewsError> {
        _pageCalls += page
        return pageResult
    }

    override suspend fun markAllSeen() {
        markAllSeenCalls++
    }
}
