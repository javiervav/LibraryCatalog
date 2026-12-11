package com.javiervav.librarycatalog.data.datasource.local

import com.javiervav.librarycatalog.domain.model.MemberCardId
import com.javiervav.librarycatalog.domain.model.MemberCardModel

/** Stored card to domain model (ADR-022). Pure: the absolute path of the image file is resolved by the caller. */
internal fun MemberCardEntity.toModel(imagePath: String): MemberCardModel =
    MemberCardModel(id = MemberCardId(id), name = name, imagePath = imagePath)
