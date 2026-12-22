package com.javiervav.librarycatalog.data.cover

import coil3.map.Mapper
import coil3.request.Options
import com.javiervav.librarycatalog.domain.model.CoverImageKey

/**
 * Turns the key that the UI hands to the image loader into the cover URL: CEGAL by ISBN or the
 * Rede's local cover by biblionumber (ADR-047, option A; ADR-051).
 */
internal class CoverImageKeyMapper : Mapper<CoverImageKey, String> {
    override fun map(data: CoverImageKey, options: Options): String = when (data) {
        is CoverImageKey.Isbn -> cegalCoverUrl(data.isbn13)
        is CoverImageKey.LocalRecord -> redeLocalCoverUrl(data.biblionumber)
    }
}
