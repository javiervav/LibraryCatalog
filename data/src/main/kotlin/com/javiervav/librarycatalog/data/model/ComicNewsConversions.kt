package com.javiervav.librarycatalog.data.model

import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.ComicNewsBookModel

/** Same cover key rules as the search results (ADR-050, ADR-051). */
internal fun ComicNewsRowDto.toModel(isNew: Boolean): ComicNewsBookModel {
    val coverIsbn = coverIsbnFrom(isbns)
    return ComicNewsBookModel(
        id = BookId(biblionumber),
        title = title,
        author = author,
        coverIsbn = coverIsbn,
        localCoverId = localCoverIdFor(coverIsbn, hasLocalCoverSlot, biblionumber),
        isNew = isNew,
    )
}
