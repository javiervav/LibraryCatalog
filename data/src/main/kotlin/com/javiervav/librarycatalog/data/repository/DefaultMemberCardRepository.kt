package com.javiervav.librarycatalog.data.repository

import com.javiervav.librarycatalog.data.datasource.local.MemberCardImagePreparer
import com.javiervav.librarycatalog.data.datasource.local.MemberCardImageStore
import com.javiervav.librarycatalog.data.datasource.local.MemberCardsLocalDataSource
import com.javiervav.librarycatalog.data.datasource.local.UnreadableImageException
import com.javiervav.librarycatalog.data.datasource.local.toModel
import com.javiervav.librarycatalog.data.di.IoDispatcher
import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.MemberCardError
import com.javiervav.librarycatalog.domain.model.MemberCardId
import com.javiervav.librarycatalog.domain.model.MemberCardModel
import com.javiervav.librarycatalog.domain.model.MemberCardRules
import com.javiervav.librarycatalog.domain.model.PreparedImageModel
import com.javiervav.librarycatalog.domain.repository.MemberCardRepository
import java.io.File
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Member cards on a local database plus private image files (ADR-041, ADR-043).
 *
 * Concurrency: every operation that touches files ([prepareImage], [addCard], [replaceImage],
 * [deleteCard]) runs inside one critical section guarded by [fileLock], and so does the orphan
 * cleanup that follows it. [MemberCardImageStore.deleteUnreferenced] deletes every file in the cards
 * directory that no row references; without the lock, a cleanup started by one operation could delete
 * the file another operation has just promoted and not yet inserted (data loss), or [prepareImage]
 * could empty the pending directory under a save in progress. The class is a `@Singleton` so that all
 * the view models share the same lock. The lock is acquired in a cancellable way; once the writes
 * start they run in [NonCancellable], so a cancellation never leaves a half-done change.
 * [renameCard] and the last-shown calls touch no files and take no lock.
 */
@Singleton
internal class DefaultMemberCardRepository @Inject constructor(
    private val local: MemberCardsLocalDataSource,
    private val images: MemberCardImageStore,
    private val preparer: MemberCardImagePreparer,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : MemberCardRepository {

    private val fileLock = Mutex()

    override fun observeCards(): Flow<List<MemberCardModel>> =
        local.observeAll().map { cards ->
            cards.map { it.toModel(images.cardFile(it.imageFile).absolutePath) }
        }

    override suspend fun getLastShownCardId(): MemberCardId? =
        local.lastShownId()?.let(::MemberCardId)

    override suspend fun setLastShownCard(id: MemberCardId) {
        local.setLastShownId(id.value)
    }

    override suspend fun prepareImage(sourceUri: String): Outcome<PreparedImageModel, MemberCardError> =
        withContext(ioDispatcher) {
            fileLock.withLock {
                when (val prepared = prepareToPendingFile(sourceUri)) {
                    is Outcome.Success -> Outcome.Success(PreparedImageModel(prepared.value.absolutePath))
                    is Outcome.Failure -> prepared
                }
            }
        }

    override suspend fun addCard(name: String, image: PreparedImageModel): Outcome<MemberCardId, MemberCardError> =
        withContext(ioDispatcher) {
            fileLock.withLock {
                withContext(NonCancellable) { saveNewCard(name, File(image.path)) }
            }
        }

    override suspend fun renameCard(id: MemberCardId, name: String): Outcome<Unit, MemberCardError> =
        if (local.rename(id.value, name)) {
            Outcome.Success(Unit)
        } else {
            Outcome.Failure(MemberCardError.NotFound)
        }

    override suspend fun replaceImage(id: MemberCardId, sourceUri: String): Outcome<Unit, MemberCardError> =
        withContext(ioDispatcher) {
            fileLock.withLock {
                when (val prepared = prepareToPendingFile(sourceUri)) {
                    is Outcome.Failure -> prepared
                    is Outcome.Success -> withContext(NonCancellable) { swapImage(id, prepared.value) }
                }
            }
        }

    override suspend fun deleteCard(id: MemberCardId) {
        withContext(ioDispatcher) {
            fileLock.withLock {
                withContext(NonCancellable) {
                    val fileName = local.delete(id.value)
                    if (fileName != null) {
                        images.delete(fileName)
                        removeOrphans()
                    }
                }
            }
        }
    }

    /**
     * Starts a new pending file (which empties the pending directory, so a leftover of an earlier
     * crash or unexpected failure is tolerated) and fills it. On any failure the file is deleted.
     * Must be called with [fileLock] held.
     */
    private suspend fun prepareToPendingFile(sourceUri: String): Outcome<File, MemberCardError> {
        var file: File? = null
        var kept = false
        try {
            val outcome = memberCardOutcomeOf {
                val target = images.newPendingFile()
                file = target
                preparer.prepare(sourceUri, target)
                target
            }
            kept = outcome is Outcome.Success
            return outcome
        } finally {
            if (!kept) file?.delete()
        }
    }

    /** Moves [pending] into the cards directory and inserts the row. Must be called with [fileLock] held. */
    private suspend fun saveNewCard(name: String, pending: File): Outcome<MemberCardId, MemberCardError> {
        var promoted: String? = null
        var saved = false
        try {
            if (!pending.isFile) return Outcome.Failure(MemberCardError.ImageUnreadable)
            val outcome = memberCardOutcomeOf {
                val fileName = images.promote(pending)
                promoted = fileName
                val id = MemberCardId(UUID.randomUUID().toString())
                if (local.insertIfBelowLimit(id.value, name, fileName, MemberCardRules.MAX_CARDS)) id else null
            }
            return when (outcome) {
                is Outcome.Failure -> outcome
                is Outcome.Success -> {
                    val id = outcome.value ?: return Outcome.Failure(MemberCardError.LimitReached)
                    saved = true
                    Outcome.Success(id)
                }
            }
        } finally {
            if (!saved) promoted?.let(images::delete)
            // The prepared file is consumed in every case; if it was moved this is a no-op.
            pending.delete()
            if (saved) removeOrphans()
        }
    }

    /** Swaps the image file of a card. Must be called with [fileLock] held. */
    private suspend fun swapImage(id: MemberCardId, pending: File): Outcome<Unit, MemberCardError> {
        var promoted: String? = null
        var swapped = false
        try {
            val outcome = memberCardOutcomeOf {
                val fileName = images.promote(pending)
                promoted = fileName
                local.replaceImageFile(id.value, fileName)
            }
            return when (outcome) {
                is Outcome.Failure -> outcome
                is Outcome.Success -> {
                    val previous = outcome.value ?: return Outcome.Failure(MemberCardError.NotFound)
                    swapped = true
                    images.delete(previous)
                    Outcome.Success(Unit)
                }
            }
        } finally {
            if (!swapped) promoted?.let(images::delete)
            pending.delete()
            if (swapped) removeOrphans()
        }
    }

    /**
     * Deletes the files no row references and the pending files (ADR-041, point 6). A failure here
     * never changes the result of the operation. Must be called with [fileLock] held.
     */
    private suspend fun removeOrphans() {
        try {
            images.deleteUnreferenced(local.imageFiles())
        } catch (_: IOException) {
            // Best effort: the next operation tries again.
        }
    }
}

/**
 * Converts the known failures of the image files into [Outcome] (ADR-011): an unreadable source is
 * [MemberCardError.ImageUnreadable] and a failure writing is [MemberCardError.StorageFailed].
 * [kotlin.coroutines.cancellation.CancellationException] and unexpected exceptions are not caught.
 */
internal inline fun <T> memberCardOutcomeOf(block: () -> T): Outcome<T, MemberCardError> =
    try {
        Outcome.Success(block())
    } catch (_: UnreadableImageException) {
        Outcome.Failure(MemberCardError.ImageUnreadable)
    } catch (_: IOException) {
        Outcome.Failure(MemberCardError.StorageFailed)
    }
