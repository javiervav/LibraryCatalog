package com.javiervav.librarycatalog.presentation.membercards

import com.javiervav.librarycatalog.domain.model.MemberCardId
import com.javiervav.librarycatalog.domain.model.aMemberCardModel
import kotlin.test.Test
import kotlin.test.assertEquals

class MemberCardsUIMapperTest {
    @Test
    fun `maps id value, name and image path`() {
        assertEquals(
            MemberCardUIModel(id = "x", name = "Mine", imagePath = "/a/b.png"),
            aMemberCardModel(id = MemberCardId("x"), name = "Mine", imagePath = "/a/b.png").toUIModel(),
        )
    }
}
