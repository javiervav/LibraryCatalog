package com.javiervav.librarycatalog.domain.model

fun aMemberCardModel(
    id: MemberCardId = MemberCardId("card-1"),
    name: String = "Tarjeta 1",
    imagePath: String = "/images/card-1",
): MemberCardModel = MemberCardModel(id = id, name = name, imagePath = imagePath)
