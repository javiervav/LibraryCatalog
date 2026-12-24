package com.javiervav.librarycatalog.presentation.favorites

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** What TalkBack says after a move: "{title}, position {position} of {total}" (M13). */
internal data class MoveAnnouncement(
    val title: String,
    val position: Int,
    val total: Int,
    /** Changes with every announcement, so that the live-region node is recreated each time. */
    val sequence: Int,
)

/**
 * Decides when a move is announced (M13) and holds the current [MoveAnnouncement]. Single steps
 * always announce; while repeating, at most once per second and once on release
 * ([shouldAnnounceMove]). A release that would repeat the last announcement is skipped.
 */
internal class MoveAnnouncer(
    private val nowMillis: () -> Long = { System.nanoTime() / 1_000_000 },
) {
    /** The announcement to expose in a polite live region, or null when there is none. */
    var current by mutableStateOf<MoveAnnouncement?>(null)
        private set

    private var lastAtMillis: Long? = null
    private var sequence = 0

    /** Announces the new position of [title] if the rules say so. Returns whether it did. */
    fun announce(title: String, position: Int, total: Int, repeating: Boolean, released: Boolean): Boolean {
        val now = nowMillis()
        val since = lastAtMillis?.let { now - it } ?: Long.MAX_VALUE
        if (!shouldAnnounceMove(repeating, released, since)) return false
        val last = current
        if (released && last != null && last.title == title && last.position == position && last.total == total) {
            return false
        }
        lastAtMillis = now
        current = MoveAnnouncement(title, position, total, ++sequence)
        return true
    }

    /** Forgets the last announcement (the mode starts or ends). */
    fun reset() {
        current = null
        lastAtMillis = null
    }
}
