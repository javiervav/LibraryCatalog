package com.javiervav.librarycatalog.data.cover

private const val GIF_HEADER_SIZE = 6
private const val GIF_MIN_SIZE = 13
private const val SCREEN_FLAGS_INDEX = 10
private const val COLOR_TABLE_FLAG = 0x80
private const val COLOR_TABLE_SIZE_MASK = 7
private const val EXTENSION_INTRODUCER = 0x21
private const val APPLICATION_EXTENSION_LABEL = 0xFF
private const val IMAGE_DESCRIPTOR = 0x2C
private const val IMAGE_DESCRIPTOR_SIZE = 10
private const val TRAILER = 0x3B

/**
 * Returns [gif] without its Application Extension blocks (0x21 0xFF, block size 11, data
 * sub-blocks, 0x00 terminator), keeping every other byte, in the same order and unchanged:
 * header, logical screen descriptor, global colour table, Graphic Control (0xF9), Comment (0xFE)
 * and Plain Text (0x01) extensions, image descriptors (0x2C) with their local colour tables and
 * LZW data, the trailer (0x3B) and any byte after it.
 *
 * Returns the very same array instance ([gif] itself) when:
 * - [gif] does not start with "GIF87a" or "GIF89a", or is shorter than 13 bytes;
 * - it has no Application Extension;
 * - its structure is unexpected: an unknown block introducer, a length or sub-block that runs past
 *   the end of the array, or the end of the array reached before the trailer (truncated).
 *
 * Pure and never throws (ADR-053).
 */
internal fun stripGifApplicationExtensions(gif: ByteArray): ByteArray {
    if (gif.size < GIF_MIN_SIZE || !hasGifSignature(gif)) return gif

    // Global colour table, if any.
    var pos = GIF_MIN_SIZE
    val screenFlags = gif.u8(SCREEN_FLAGS_INDEX)
    if (screenFlags and COLOR_TABLE_FLAG != 0) pos += colorTableBytes(screenFlags)
    if (pos > gif.size) return gif

    // Start offsets (inclusive) and end offsets (exclusive) of the blocks to drop.
    val removed = ArrayList<IntArray>()
    var finished = false
    while (!finished) {
        if (pos >= gif.size) return gif // truncated: no trailer
        when (gif.u8(pos)) {
            TRAILER -> finished = true
            EXTENSION_INTRODUCER -> {
                if (pos + 2 > gif.size) return gif
                val label = gif.u8(pos + 1)
                val end = skipSubBlocks(gif, pos + 2)
                if (end < 0) return gif
                if (label == APPLICATION_EXTENSION_LABEL) removed.add(intArrayOf(pos, end))
                pos = end
            }
            IMAGE_DESCRIPTOR -> {
                if (pos + IMAGE_DESCRIPTOR_SIZE > gif.size) return gif
                val flags = gif.u8(pos + IMAGE_DESCRIPTOR_SIZE - 1)
                var next = pos + IMAGE_DESCRIPTOR_SIZE
                if (flags and COLOR_TABLE_FLAG != 0) next += colorTableBytes(flags)
                next += 1 // minimum LZW code size
                if (next > gif.size) return gif
                val end = skipSubBlocks(gif, next)
                if (end < 0) return gif
                pos = end
            }
            else -> return gif
        }
    }
    if (removed.isEmpty()) return gif

    val removedSize = removed.sumOf { it[1] - it[0] }
    val out = ByteArray(gif.size - removedSize)
    var from = 0
    var to = 0
    for ((start, end) in removed) {
        System.arraycopy(gif, from, out, to, start - from)
        to += start - from
        from = end
    }
    System.arraycopy(gif, from, out, to, gif.size - from)
    return out
}

private fun hasGifSignature(gif: ByteArray): Boolean {
    val signature = String(gif, 0, GIF_HEADER_SIZE, Charsets.ISO_8859_1)
    return signature == "GIF87a" || signature == "GIF89a"
}

private fun ByteArray.u8(index: Int): Int = this[index].toInt() and 0xFF

private fun colorTableBytes(flags: Int): Int = 3 * (1 shl ((flags and COLOR_TABLE_SIZE_MASK) + 1))

/**
 * Skips data sub-blocks starting at [start] up to and including the 0x00 terminator. Returns the
 * offset after it, or -1 if a length runs past the end of the array.
 */
private fun skipSubBlocks(gif: ByteArray, start: Int): Int {
    var pos = start
    while (true) {
        if (pos >= gif.size) return -1
        val length = gif.u8(pos)
        if (length == 0) return pos + 1
        pos += length + 1
    }
}
