package com.javiervav.librarycatalog.domain.model

/**
 * Key that :presentation hands to the image loader. Not a business model; never part of a
 * UIState, UIModel or callback. The domain only says "by ISBN" or "by catalogue record"; the
 * source and the URL are built only in :data.
 */
sealed interface CoverImageKey {
    data class Isbn(val isbn13: String) : CoverImageKey

    /** The catalogue's own (local) cover of a record; [biblionumber] = BookId.value, digits only. */
    data class LocalRecord(val biblionumber: String) : CoverImageKey
}
