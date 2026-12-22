package com.javiervav.librarycatalog.data.datasource.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
internal abstract class FavoritesDao {

    /** Saved order: position key descending (manual order, new favorites on top). */
    @Transaction
    @Query("SELECT * FROM favorites ORDER BY addedOrder DESC")
    abstract fun observeAll(): Flow<List<FavoriteWithShelfMarks>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE biblionumber = :biblionumber)")
    abstract fun observeIsFavorite(biblionumber: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE biblionumber = :biblionumber)")
    abstract suspend fun isFavorite(biblionumber: String): Boolean

    @Query("SELECT COALESCE(MAX(addedOrder), 0) FROM favorites")
    abstract suspend fun maxAddedOrder(): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertFavorite(favorite: FavoriteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAuthors(authors: List<AuthorEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertShelfMarks(shelfMarks: List<ShelfMarkEntity>)

    @Query("SELECT biblionumber FROM favorites ORDER BY addedOrder DESC")
    abstract suspend fun idsInOrder(): List<String>

    @Query("UPDATE favorites SET addedOrder = :position WHERE biblionumber = :biblionumber")
    abstract suspend fun updatePosition(biblionumber: String, position: Long)

    @Query("DELETE FROM favorites WHERE biblionumber = :biblionumber")
    abstract suspend fun delete(biblionumber: String)

    @Query("DELETE FROM favorite_shelf_marks WHERE biblionumber = :biblionumber")
    abstract suspend fun deleteShelfMarks(biblionumber: String)

    /** Insert-or-ignore in one transaction: an existing favorite keeps its data and its position. */
    @Transaction
    open suspend fun insert(favorite: FavoriteWithShelfMarks) {
        if (isFavorite(favorite.favorite.biblionumber)) return
        insertFavorite(favorite.favorite.copy(addedOrder = maxAddedOrder() + 1))
        insertAuthors(favorite.authors)
        insertShelfMarks(favorite.shelfMarks)
    }

    @Query("UPDATE favorites SET coverIsbn = :coverIsbn, localCoverId = :localCoverId WHERE biblionumber = :biblionumber")
    abstract suspend fun updateCoverKey(biblionumber: String, coverIsbn: String?, localCoverId: String?)

    /** Replaces the shelf marks and sets the cover key in one transaction, only if the favorite exists (ADR-054). */
    @Transaction
    open suspend fun refreshFromDetailIfFavorite(
        biblionumber: String,
        shelfMarks: List<ShelfMarkEntity>,
        coverIsbn: String?,
        localCoverId: String?,
    ) {
        if (!isFavorite(biblionumber)) return
        deleteShelfMarks(biblionumber)
        insertShelfMarks(shelfMarks)
        updateCoverKey(biblionumber, coverIsbn, localCoverId)
    }

    /** Rewrites the position key in one transaction; writes nothing if the order does not change. */
    @Transaction
    open suspend fun reorder(orderedIds: List<String>) {
        val current = idsInOrder()
        val merged = mergeOrder(current, orderedIds)
        if (merged == current) return
        merged.forEachIndexed { index, id -> updatePosition(id, (merged.size - index).toLong()) }
    }
}
