package com.javiervav.librarycatalog.data.datasource.local

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey
import androidx.room3.Relation

/**
 * Saved copy of a favorite (ADR-033). [addedOrder] is the position key (ADR-037): the higher,
 * the nearer the top. Insert sets it to MAX + 1 (new on top); reorder rewrites it with n..1.
 * The name is historical; the schema does not change.
 */
@Entity(tableName = "favorites")
internal data class FavoriteEntity(
    @PrimaryKey val biblionumber: String,
    val title: String,
    val year: String?,
    val addedOrder: Long,
    val coverIsbn: String?, // ADR-054; NULL for rows migrated from version 1
    val localCoverId: String?, // ADR-054; NULL for rows migrated from version 1
)

@Entity(
    tableName = "favorite_authors",
    primaryKeys = ["biblionumber", "position"],
    foreignKeys = [
        ForeignKey(
            entity = FavoriteEntity::class,
            parentColumns = ["biblionumber"],
            childColumns = ["biblionumber"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
internal data class AuthorEntity(
    val biblionumber: String,
    val position: Int,
    val name: String,
)

@Entity(
    tableName = "favorite_shelf_marks",
    primaryKeys = ["biblionumber", "position"],
    foreignKeys = [
        ForeignKey(
            entity = FavoriteEntity::class,
            parentColumns = ["biblionumber"],
            childColumns = ["biblionumber"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
internal data class ShelfMarkEntity(
    val biblionumber: String,
    val position: Int,
    val callNumber: String?,
    val location: String?,
)

/** A favorite with its authors and shelf marks. Relation order is not guaranteed: sort by `position`. */
internal data class FavoriteWithShelfMarks(
    @Embedded val favorite: FavoriteEntity,
    @Relation(parentColumns = ["biblionumber"], entityColumns = ["biblionumber"])
    val authors: List<AuthorEntity>,
    @Relation(parentColumns = ["biblionumber"], entityColumns = ["biblionumber"])
    val shelfMarks: List<ShelfMarkEntity>,
)
