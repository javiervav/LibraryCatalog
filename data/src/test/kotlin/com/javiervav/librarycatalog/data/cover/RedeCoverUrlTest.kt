package com.javiervav.librarycatalog.data.cover

import kotlin.test.Test
import kotlin.test.assertEquals

class RedeCoverUrlTest {

    @Test
    fun `biblionumber 1567555 gives the single request URL of koha-opac 6_10_3`() {
        assertEquals(
            "https://catalogo-rbgalicia.xunta.gal/cgi-bin/koha/opac-image.pl?thumbnail=1&biblionumber=1567555",
            redeLocalCoverUrl("1567555"),
        )
    }

    @Test
    fun `URL is the prefix followed by the biblionumber`() {
        assertEquals(REDE_LOCAL_COVER_PREFIX + "42", redeLocalCoverUrl("42"))
    }
}
