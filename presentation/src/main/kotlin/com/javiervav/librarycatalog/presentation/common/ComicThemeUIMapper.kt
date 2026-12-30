package com.javiervav.librarycatalog.presentation.common

import com.javiervav.librarycatalog.domain.model.ComicThemeModel

internal fun ComicThemeUIModel.toModel(): ComicThemeModel = when (this) {
    ComicThemeUIModel.ADVENTURE -> ComicThemeModel.ADVENTURE
    ComicThemeUIModel.FANTASY -> ComicThemeModel.FANTASY
    ComicThemeUIModel.SCIENCE_FICTION -> ComicThemeModel.SCIENCE_FICTION
    ComicThemeUIModel.HORROR -> ComicThemeModel.HORROR
    ComicThemeUIModel.MYSTERY -> ComicThemeModel.MYSTERY
    ComicThemeUIModel.HUMOR -> ComicThemeModel.HUMOR
    ComicThemeUIModel.HISTORICAL -> ComicThemeModel.HISTORICAL
    ComicThemeUIModel.BIOGRAPHICAL -> ComicThemeModel.BIOGRAPHICAL
    ComicThemeUIModel.EVERYDAY_LIFE -> ComicThemeModel.EVERYDAY_LIFE
    ComicThemeUIModel.SOCIAL_POLITICAL -> ComicThemeModel.SOCIAL_POLITICAL
    ComicThemeUIModel.SUPERHERO -> ComicThemeModel.SUPERHERO
    ComicThemeUIModel.MANGA -> ComicThemeModel.MANGA
    ComicThemeUIModel.ROMANCE -> ComicThemeModel.ROMANCE
    ComicThemeUIModel.EROTIC -> ComicThemeModel.EROTIC
}

internal fun ComicThemeModel.toUIModel(): ComicThemeUIModel = when (this) {
    ComicThemeModel.ADVENTURE -> ComicThemeUIModel.ADVENTURE
    ComicThemeModel.FANTASY -> ComicThemeUIModel.FANTASY
    ComicThemeModel.SCIENCE_FICTION -> ComicThemeUIModel.SCIENCE_FICTION
    ComicThemeModel.HORROR -> ComicThemeUIModel.HORROR
    ComicThemeModel.MYSTERY -> ComicThemeUIModel.MYSTERY
    ComicThemeModel.HUMOR -> ComicThemeUIModel.HUMOR
    ComicThemeModel.HISTORICAL -> ComicThemeUIModel.HISTORICAL
    ComicThemeModel.BIOGRAPHICAL -> ComicThemeUIModel.BIOGRAPHICAL
    ComicThemeModel.EVERYDAY_LIFE -> ComicThemeUIModel.EVERYDAY_LIFE
    ComicThemeModel.SOCIAL_POLITICAL -> ComicThemeUIModel.SOCIAL_POLITICAL
    ComicThemeModel.SUPERHERO -> ComicThemeUIModel.SUPERHERO
    ComicThemeModel.MANGA -> ComicThemeUIModel.MANGA
    ComicThemeModel.ROMANCE -> ComicThemeUIModel.ROMANCE
    ComicThemeModel.EROTIC -> ComicThemeUIModel.EROTIC
}
