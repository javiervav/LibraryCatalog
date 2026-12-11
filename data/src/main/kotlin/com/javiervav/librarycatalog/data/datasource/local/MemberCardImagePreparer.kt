package com.javiervav.librarycatalog.data.datasource.local

import java.io.File

/** Longest side, in pixels, that a stored member card image may have without being reduced (ADR-043). */
internal const val MAX_LONG_SIDE_PX = 4096

/** Most pixels (width * height) that a stored member card image may have without being reduced (ADR-043). */
internal const val MAX_PIXELS = 4096 * 4096

/** Thrown for any failure reading or decoding the source (not an image, damaged, no permission). */
internal class UnreadableImageException(cause: Throwable? = null) : Exception(cause)

/** Copies a picked image into the app's own file and, only if it is too big, reduces it (ADR-043). */
internal interface MemberCardImagePreparer {
    /**
     * Copies [sourceUri] into [target], validates it and, if over the limits, rewrites [target]
     * as a reduced PNG (ADR-043, point 2). Runs on the injected IO dispatcher.
     * Throws [UnreadableImageException] (source) or [java.io.IOException] (writing [target]).
     */
    suspend fun prepare(sourceUri: String, target: File)
}

/** True when both sides are positive, so the image has real dimensions. Pure. */
internal fun hasValidDimensions(width: Int, height: Int): Boolean = width > 0 && height > 0

/**
 * Smallest power of 2 that leaves the long side <= [MAX_LONG_SIDE_PX] and width * height <= [MAX_PIXELS].
 * Sides are rounded up after dividing, the conservative reading of what the decoder produces. Pure.
 * Requires valid dimensions (see [hasValidDimensions]).
 */
internal fun sampleSizeFor(width: Int, height: Int): Int {
    require(hasValidDimensions(width, height)) { "Invalid dimensions: ${width}x$height" }
    var sampleSize = 1L
    while (!fits(width, height, sampleSize)) sampleSize *= 2
    return sampleSize.toInt()
}

private fun fits(width: Int, height: Int, sampleSize: Long): Boolean {
    val w = (width + sampleSize - 1) / sampleSize
    val h = (height + sampleSize - 1) / sampleSize
    return maxOf(w, h) <= MAX_LONG_SIDE_PX && w * h <= MAX_PIXELS
}
