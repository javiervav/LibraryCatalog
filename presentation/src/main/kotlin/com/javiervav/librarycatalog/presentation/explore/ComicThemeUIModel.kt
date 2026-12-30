package com.javiervav.librarycatalog.presentation.explore

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.javiervav.librarycatalog.presentation.R

/** Tiles in screen order. [name] is stored in the navigation key: constants are never renamed. */
enum class ComicThemeUIModel(@StringRes val labelRes: Int, @DrawableRes val iconRes: Int) {
    ADVENTURE(R.string.explore_theme_adventure, R.drawable.ic_hiking),
    FANTASY(R.string.explore_theme_fantasy, R.drawable.ic_castle),
    SCIENCE_FICTION(R.string.explore_theme_science_fiction, R.drawable.ic_rocket_launch),
    HORROR(R.string.explore_theme_horror, R.drawable.ic_skull),
    MYSTERY(R.string.explore_theme_mystery, R.drawable.ic_fingerprint),
    HUMOR(R.string.explore_theme_humor, R.drawable.ic_sentiment_very_satisfied),
    HISTORICAL(R.string.explore_theme_historical, R.drawable.ic_history_edu),
    BIOGRAPHICAL(R.string.explore_theme_biographical, R.drawable.ic_person),
    EVERYDAY_LIFE(R.string.explore_theme_everyday_life, R.drawable.ic_local_cafe),
    SOCIAL_POLITICAL(R.string.explore_theme_social_political, R.drawable.ic_campaign),
    SUPERHERO(R.string.explore_theme_superhero, R.drawable.ic_bolt),
    MANGA(R.string.explore_theme_manga, R.drawable.ic_auto_stories),
    ROMANCE(R.string.explore_theme_romance, R.drawable.ic_local_florist),
    EROTIC(R.string.explore_theme_erotic, R.drawable.ic_local_fire_department),
}
