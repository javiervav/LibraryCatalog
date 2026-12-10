package com.javiervav.librarycatalog.data.datasource.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
internal abstract class FavoritesDao {

    /** Most recently added first. */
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

    /** Replaces the shelf marks in one transaction, only if the favorite exists. */
    @Transaction
    open suspend fun replaceShelfMarksIfFavorite(biblionumber: String, shelfMarks: List<ShelfMarkEntity>) {
        if (!isFavorite(biblionumber)) return
        deleteShelfMarks(biblionumber)
        insertShelfMarks(shelfMarks)
    }
}
