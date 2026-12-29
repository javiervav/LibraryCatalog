package com.javiervav.librarycatalog.data.datasource.local

import androidx.room3.Database
import androidx.room3.RoomDatabase

/** Comic news database (ADR-062): its own file, separate from the favorites and member cards ones. */
@Database(
    entities = [KnownComicEntity::class, ComicNewsStateEntity::class],
    version = 1,
    exportSchema = true,
)
internal abstract class ComicNewsDatabase : RoomDatabase() {
    abstract fun comicNewsDao(): ComicNewsDao
}
