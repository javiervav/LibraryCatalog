package com.javiervav.librarycatalog.presentation.common

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.javiervav.librarycatalog.presentation.R

/**
 * Themes of the "Infantil" side of Explore, in screen order (explorar-infantil.md, section 3).
 * [name] is stored in the navigation key: never rename them.
 */
enum class ChildrenThemeUIModel(@StringRes val labelRes: Int, @DrawableRes val iconRes: Int) {
    STORIES(R.string.children_theme_stories, R.drawable.ic_menu_book),
    ANIMALS(R.string.children_theme_animals, R.drawable.ic_pets),
    ADVENTURE(R.string.children_theme_adventure, R.drawable.ic_hiking),
    FANTASY(R.string.children_theme_fantasy, R.drawable.ic_castle),
    HUMOR(R.string.children_theme_humor, R.drawable.ic_sentiment_very_satisfied),
    MYSTERY(R.string.children_theme_mystery, R.drawable.ic_fingerprint),
    SCARY(R.string.children_theme_scary, R.drawable.ic_skull),
    REAL_LIFE(R.string.children_theme_real_life, R.drawable.ic_home),
    WORLD_AROUND_ME(R.string.children_theme_world_around_me, R.drawable.ic_public),
    POETRY_AND_SONGS(R.string.children_theme_poetry_and_songs, R.drawable.ic_music_note),
    SURPRISE_BOOKS(R.string.children_theme_surprise_books, R.drawable.ic_redeem),
    COMIC(R.string.children_theme_comic, R.drawable.ic_comic_bubble),
}
