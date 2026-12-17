package com.javiervav.librarycatalog.domain.model

/**
 * Key that :presentation hands to the image loader. Not a business model; never part of a
 * UIState, UIModel or callback. The image URL is built only in :data.
 */
data class CoverImageKey(val isbn13: String)
