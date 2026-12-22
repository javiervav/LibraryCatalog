package com.javiervav.librarycatalog.data.cover

import java.io.ByteArrayOutputStream

/** Builds synthetic GIFs for tests: no third-party file is involved (ADR-053, point 6). */
internal class SyntheticGif(version: String = "GIF89a", globalTable: Boolean = true) {

    private val out = ByteArrayOutputStream()

    init {
        out.write(version.toByteArray(Charsets.ISO_8859_1))
        // 2 x 2 logical screen; flags: global table of 2 colours (size bits 0) or none.
        out.write(byteArrayOf(2, 0, 2, 0, if (globalTable) 0x80.toByte() else 0, 0, 0))
        if (globalTable) out.write(byteArrayOf(0, 0, 0, -1, -1, -1))
    }

    fun raw(bytes: ByteArray) = apply { out.write(bytes) }

    /** Application extension with [identifier] (11 bytes) and [payload] split in sub-blocks of at most 255 bytes. */
    fun application(identifier: String, payload: ByteArray = ByteArray(0)) = apply {
        require(identifier.length == 11)
        out.write(byteArrayOf(0x21, 0xFF.toByte(), 11))
        out.write(identifier.toByteArray(Charsets.ISO_8859_1))
        subBlocks(payload)
    }

    fun netscapeLoop() = application("NETSCAPE2.0", byteArrayOf(1, 0, 0))

    fun graphicControl() = apply { out.write(byteArrayOf(0x21, 0xF9.toByte(), 4, 0, 0, 0, 0, 0)) }

    fun comment(text: String) = apply {
        out.write(byteArrayOf(0x21, 0xFE.toByte()))
        subBlocks(text.toByteArray(Charsets.ISO_8859_1))
    }

    /** 2 x 2 image; with [localTable] it carries a local colour table of 2 colours. */
    fun image(localTable: Boolean = false) = apply {
        out.write(byteArrayOf(0x2C, 0, 0, 0, 0, 2, 0, 2, 0, if (localTable) 0x80.toByte() else 0))
        if (localTable) out.write(byteArrayOf(9, 9, 9, 7, 7, 7))
        out.write(byteArrayOf(2)) // minimum LZW code size
        subBlocks(byteArrayOf(0x04, 0x5C)) // valid LZW for four 0 pixels; copied, never interpreted
    }

    fun trailer() = apply { out.write(0x3B) }

    fun build(): ByteArray = out.toByteArray()

    private fun subBlocks(payload: ByteArray) {
        var offset = 0
        while (offset < payload.size) {
            val length = minOf(255, payload.size - offset)
            out.write(length)
            out.write(payload, offset, length)
            offset += length
        }
        out.write(0)
    }

    companion object {
        /** Length in bytes of an application extension with the given payload size. */
        fun applicationSize(payloadSize: Int): Int {
            val subBlocks = (payloadSize + 254) / 255
            return 3 + 11 + payloadSize + subBlocks + 1
        }
    }
}
