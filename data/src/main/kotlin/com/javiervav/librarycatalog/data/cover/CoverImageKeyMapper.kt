package com.javiervav.librarycatalog.data.cover

import coil3.map.Mapper
import coil3.request.Options
import com.javiervav.librarycatalog.domain.model.CoverImageKey

/** Turns the key that the UI hands to the image loader into the CEGAL cover URL (ADR-047, option A). */
internal class CoverImageKeyMapper : Mapper<CoverImageKey, String> {
    override fun map(data: CoverImageKey, options: Options): String = cegalCoverUrl(data.isbn13)
}
