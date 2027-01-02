package com.javiervav.librarycatalog.presentation.common

import com.javiervav.librarycatalog.domain.model.ChildrenThemeModel

internal fun ChildrenThemeUIModel.toModel(): ChildrenThemeModel = when (this) {
    ChildrenThemeUIModel.STORIES -> ChildrenThemeModel.STORIES
    ChildrenThemeUIModel.ANIMALS -> ChildrenThemeModel.ANIMALS
    ChildrenThemeUIModel.ADVENTURE -> ChildrenThemeModel.ADVENTURE
    ChildrenThemeUIModel.FANTASY -> ChildrenThemeModel.FANTASY
    ChildrenThemeUIModel.HUMOR -> ChildrenThemeModel.HUMOR
    ChildrenThemeUIModel.MYSTERY -> ChildrenThemeModel.MYSTERY
    ChildrenThemeUIModel.SCARY -> ChildrenThemeModel.SCARY
    ChildrenThemeUIModel.REAL_LIFE -> ChildrenThemeModel.REAL_LIFE
    ChildrenThemeUIModel.WORLD_AROUND_ME -> ChildrenThemeModel.WORLD_AROUND_ME
    ChildrenThemeUIModel.POETRY_AND_SONGS -> ChildrenThemeModel.POETRY_AND_SONGS
    ChildrenThemeUIModel.SURPRISE_BOOKS -> ChildrenThemeModel.SURPRISE_BOOKS
    ChildrenThemeUIModel.COMIC -> ChildrenThemeModel.COMIC
}
