package com.javiervav.librarycatalog.presentation.explore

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
