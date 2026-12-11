package com.javiervav.librarycatalog.presentation.membercards

import com.javiervav.librarycatalog.domain.model.MemberCardModel

internal fun MemberCardModel.toUIModel(): MemberCardUIModel =
    MemberCardUIModel(id = id.value, name = name, imagePath = imagePath)
