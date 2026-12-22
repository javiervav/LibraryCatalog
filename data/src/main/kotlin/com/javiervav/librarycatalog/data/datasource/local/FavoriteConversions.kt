package com.javiervav.librarycatalog.data.datasource.local

import com.javiervav.librarycatalog.data.model.storedFavoriteCoverKey
import com.javiervav.librarycatalog.domain.model.BookCopyModel
import com.javiervav.librarycatalog.domain.model.BookDetailModel
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.FavoriteModel
import com.javiervav.librarycatalog.domain.model.ShelfMarkModel

/**
 * Detail to storable favorite (ADR-033). Authors and copies keep their order through `position`.
 * The insertion order is assigned by the DAO on insert, so [FavoriteEntity.addedOrder] is a placeholder here.
 */
internal fun BookDetailModel.toFavoriteWithShelfMarks(): FavoriteWithShelfMarks =
    FavoriteWithShelfMarks(
        favorite = FavoriteEntity(
            biblionumber = id.value,
            title = title,
            year = year,
            addedOrder = 0,
            coverIsbn = coverIsbn,
            localCoverId = localCoverId,
        ),
        authors = authors.mapIndexed { index, name ->
            AuthorEntity(biblionumber = id.value, position = index, name = name)
        },
        shelfMarks = copies.toShelfMarkEntities(id.value),
    )

/** Copies to shelf marks (call number and room only, no status), same order. */
internal fun List<BookCopyModel>.toShelfMarkEntities(biblionumber: String): List<ShelfMarkEntity> =
    mapIndexed { index, copy ->
        ShelfMarkEntity(
            biblionumber = biblionumber,
            position = index,
            callNumber = copy.callNumber,
            location = copy.location,
        )
    }

/** Stored favorite to domain model (ADR-022). Relation rows are sorted by `position`. */
internal fun FavoriteWithShelfMarks.toModel(): FavoriteModel {
    val (coverIsbn, localCoverId) = storedFavoriteCoverKey(
        storedCoverIsbn = favorite.coverIsbn,
        storedLocalCoverId = favorite.localCoverId,
        biblionumber = favorite.biblionumber,
    )
    return FavoriteModel(
        id = BookId(favorite.biblionumber),
        title = favorite.title,
        authors = authors.sortedBy { it.position }.map { it.name },
        year = favorite.year,
        shelfMarks = shelfMarks.sortedBy { it.position }.map {
            ShelfMarkModel(callNumber = it.callNumber, location = it.location)
        },
        coverIsbn = coverIsbn,
        localCoverId = localCoverId,
    )
}
