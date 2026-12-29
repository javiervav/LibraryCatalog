package com.javiervav.librarycatalog.data.datasource.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
internal abstract class ComicNewsDao {

    @Query("SELECT biblionumber FROM known_comics WHERE seen = 0")
    abstract fun observeUnseenIds(): Flow<List<String>>

    @Query("SELECT biblionumber FROM known_comics WHERE seen = 0")
    abstract suspend fun unseenIds(): List<String>

    @Query("SELECT * FROM comic_news_state WHERE id = ${ComicNewsStateEntity.STATE_ID}")
    abstract fun observeState(): Flow<ComicNewsStateEntity?>

    @Query("SELECT * FROM comic_news_state WHERE id = ${ComicNewsStateEntity.STATE_ID}")
    abstract suspend fun state(): ComicNewsStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsertState(state: ComicNewsStateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun upsertComics(comics: List<KnownComicEntity>)

    /** Known comics keep their seen mark. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertUnknown(comics: List<KnownComicEntity>)

    @Query("UPDATE known_comics SET seen = 1 WHERE biblionumber = :biblionumber")
    abstract suspend fun markSeen(biblionumber: String)

    /** See [ComicNewsLocalDataSource.recordCheck]. */
    @Transaction
    open suspend fun recordCheck(ids: List<String>, day: Long) {
        var state = state() ?: ComicNewsStateEntity()
        if (ids.isNotEmpty()) {
            if (state.baselineDone) {
                insertUnknown(ids.map { KnownComicEntity(it, seen = false) })
            } else {
                upsertComics(ids.map { KnownComicEntity(it, seen = true) })
                state = state.copy(baselineDone = true)
            }
        }
        upsertState(state.copy(lastCheckDay = day, lastTotal = ids.toSet().size))
    }

    @Transaction
    open suspend fun recordFailedCheck(day: Long?) {
        val state = state() ?: ComicNewsStateEntity()
        upsertState(state.copy(lastCheckDay = day ?: state.lastCheckDay, lastTotal = null))
    }

    /** See [ComicNewsLocalDataSource.recordPage]. */
    @Transaction
    open suspend fun recordPage(ids: List<String>): Set<String> {
        if (state()?.baselineDone != true) return emptySet()
        insertUnknown(ids.map { KnownComicEntity(it, seen = false) })
        return unseenIds().intersect(ids.toSet())
    }

    /** One statement per id, so there is no limit on the number of SQL variables. */
    @Transaction
    open suspend fun markAllAsSeen(ids: Set<String>) {
        ids.forEach { markSeen(it) }
    }
}
