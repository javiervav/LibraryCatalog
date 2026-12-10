package com.javiervav.librarycatalog.presentation.favorites

private const val NO_BREAK_SPACE = ' '

/**
 * Replaces the spaces of a call number with non-breaking spaces (U+00A0) so that a long call
 * number is never split across lines (design: "sin partir"; ui-models.md, 5c.7). Done when the
 * text is composed in the UI, not in the UIModel.
 */
internal fun String.withNonBreakingSpaces(): String = replace(' ', NO_BREAK_SPACE)

/**
 * Joins the spoken parts of a card into one sentence list: "Title. Signatura X. Sala Y. State."
 * Blank parts are skipped. The visible punctuation (colons) is never part of the parts.
 */
internal fun spokenDescription(parts: List<String>): String =
    parts.filter { it.isNotBlank() }.joinToString(separator = ". ", postfix = ".")

/** Opacity of the lifted card's buttons (design 12.2: dimmed; mockup: 60 %). */
internal const val LiftedIconAlpha = 0.6f

/**
 * Opacity of a button of the card for a [liftProgress] from 0 (resting) to 1 (lifted). Only the
 * buttons are dimmed; the rest line and the footer of a multiple-block card are body (ADR-040).
 */
internal fun buttonAlpha(liftProgress: Float): Float = 1f - (1f - LiftedIconAlpha) * liftProgress
