package com.javiervav.librarycatalog.data.repository

import com.javiervav.librarycatalog.data.datasource.local.ComicNewsLocalDataSource
import com.javiervav.librarycatalog.data.datasource.remote.ComicNewsRemoteDataSource
import com.javiervav.librarycatalog.data.datasource.remote.ListUnavailableException
import com.javiervav.librarycatalog.data.datasource.remote.SourceException
import com.javiervav.librarycatalog.data.model.toModel
import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.ComicNewsError
import com.javiervav.librarycatalog.domain.model.ComicNewsPageModel
import com.javiervav.librarycatalog.domain.model.ComicNewsStatusModel
import com.javiervav.librarycatalog.domain.repository.ComicNewsRepository
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.UnknownHostException
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Exit plan of the automatic check (ADR-061): false = the app never asks on its own. */
internal const val COMIC_NEWS_DAILY_CHECK_ENABLED = true

/**
 * False only if [error] shows that the request never reached the server (no connection), so the
 * next launch may try again. Anything else, timeouts included, uses up the check of the day.
 */
internal fun consumesDailyCheck(error: Exception): Boolean =
    error !is UnknownHostException && error !is ConnectException && error !is NoRouteToHostException

/**
 * Comic news list (ADR-060 to ADR-062). Must be a singleton: [seenThisLaunch] lives only in
 * memory, so the "new" label disappears when the process starts again.
 */
@Singleton
internal class DefaultComicNewsRepository @Inject constructor(
    private val remote: ComicNewsRemoteDataSource,
    private val local: ComicNewsLocalDataSource,
    private val clock: Clock,
) : ComicNewsRepository {

    /** Ids that were unseen and have been seen since the app launched. */
    private val seenThisLaunch = MutableStateFlow(emptySet<String>())

    /** Keeps two overlapping checks from sending two requests. */
    private val checkMutex = Mutex()

    override fun observeStatus(): Flow<ComicNewsStatusModel> =
        combine(local.observeUnseenIds(), seenThisLaunch, local.observeLastTotal()) { unseen, seen, total ->
            ComicNewsStatusModel(
                hasUnseen = unseen.isNotEmpty(),
                newCount = (unseen + seen).size,
                totalCount = total,
            )
        }.distinctUntilChanged()

    override suspend fun checkForNews(): Outcome<Unit, ComicNewsError> = checkMutex.withLock {
        val today = LocalDate.now(clock).toEpochDay()
        if (!COMIC_NEWS_DAILY_CHECK_ENABLED || local.lastCheckDay() == today) {
            return@withLock Outcome.Success(Unit)
        }
        comicNewsOutcomeOf(
            onFailure = { error -> local.recordFailedCheck(today.takeIf { _ -> consumesDailyCheck(error) }) },
        ) {
            local.recordCheck(remote.getAllIds(), today)
        }
    }

    override suspend fun getPage(page: Int): Outcome<ComicNewsPageModel, ComicNewsError> =
        comicNewsOutcomeOf {
            val dto = remote.getPage(page + 1)
            val unseen = local.recordPage(dto.rows.map { it.biblionumber })
            val seen = seenThisLaunch.value
            ComicNewsPageModel(
                books = dto.rows.map {
                    it.toModel(isNew = it.biblionumber in unseen || it.biblionumber in seen)
                },
                hasMore = dto.hasNextPage,
            )
        }

    override suspend fun markAllSeen() {
        val pending = local.unseenIds()
        // Remembered before being marked, so the count of new ones never drops in between.
        seenThisLaunch.update { it + pending }
        local.markSeen(pending)
    }
}

/**
 * Converts the known failures of the comic news sources into [Outcome] (ADR-011), after giving
 * [onFailure] the exception. Cancellation is not caught, so it propagates.
 */
private inline fun <T> comicNewsOutcomeOf(
    onFailure: (Exception) -> Unit = {},
    block: () -> T,
): Outcome<T, ComicNewsError> =
    try {
        Outcome.Success(block())
    } catch (e: IOException) {
        onFailure(e)
        Outcome.Failure(ComicNewsError.Network)
    } catch (e: SourceException) {
        onFailure(e)
        Outcome.Failure(ComicNewsError.Source)
    } catch (e: ListUnavailableException) {
        onFailure(e)
        Outcome.Failure(ComicNewsError.ListUnavailable)
    }
