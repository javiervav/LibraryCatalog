package com.javiervav.librarycatalog.data.datasource.local

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(
    entities = [FavoriteEntity::class, AuthorEntity::class, ShelfMarkEntity::class],
    version = 1,
    exportSchema = true,
)
internal abstract class FavoritesDatabase : RoomDatabase() {
    abstract fun favoritesDao(): FavoritesDao
}
