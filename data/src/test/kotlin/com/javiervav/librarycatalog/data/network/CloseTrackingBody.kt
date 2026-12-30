package com.javiervav.librarycatalog.data.network

import okhttp3.MediaType
import okhttp3.ResponseBody
import okio.Buffer
import okio.BufferedSource
import okio.ForwardingSource
import okio.buffer

/** Response body that records whether it was closed. */
internal class CloseTrackingBody(
    private val bytes: ByteArray = ByteArray(0),
    private val mediaType: MediaType? = null,
) : ResponseBody() {

    var closed = false
        private set

    private val source: BufferedSource = object : ForwardingSource(Buffer().write(bytes)) {
        override fun close() {
            closed = true
            super.close()
        }
    }.buffer()

    override fun contentType(): MediaType? = mediaType

    override fun contentLength(): Long = bytes.size.toLong()

    override fun source(): BufferedSource = source
}
