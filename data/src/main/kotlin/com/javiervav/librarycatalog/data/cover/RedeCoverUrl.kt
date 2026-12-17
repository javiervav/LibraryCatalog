package com.javiervav.librarycatalog.data.cover

/** URL prefix of the Rede's local covers (ADR-051, 3d.1). The id is the biblionumber. */
internal const val REDE_LOCAL_COVER_PREFIX: String =
    "https://catalogo-rbgalicia.xunta.gal/cgi-bin/koha/opac-image.pl?thumbnail=1&biblionumber="

/** Local cover URL of a record, from its biblionumber (digits only, validated upstream). */
internal fun redeLocalCoverUrl(biblionumber: String): String = REDE_LOCAL_COVER_PREFIX + biblionumber
