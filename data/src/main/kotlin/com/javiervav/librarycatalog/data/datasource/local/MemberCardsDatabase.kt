package com.javiervav.librarycatalog.data.datasource.local

import androidx.room3.Database
import androidx.room3.RoomDatabase

/** Member cards database (ADR-041): its own file, separate from `favorites.db`. */
@Database(
    entities = [MemberCardEntity::class, LastShownMemberCardEntity::class],
    version = 1,
    exportSchema = true,
)
internal abstract class MemberCardsDatabase : RoomDatabase() {
    abstract fun memberCardsDao(): MemberCardsDao
}
