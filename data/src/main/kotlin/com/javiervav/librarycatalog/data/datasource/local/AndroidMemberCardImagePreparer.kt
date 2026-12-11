package com.javiervav.librarycatalog.data.datasource.local

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.javiervav.librarycatalog.data.di.IoDispatcher
import java.io.File
import java.io.IOException
import java.io.InputStream
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/**
 * The only class of `:data` that uses `ContentResolver`, `Uri`, `Bitmap` and `BitmapFactory` (ADR-043).
 * The picked file is copied byte for byte; only if it is over the limits is it decoded with `inSampleSize`
 * and rewritten as a lossless PNG, so barcodes and QR codes are never degraded by lossy compression.
 */
internal class AndroidMemberCardImagePreparer @Inject constructor(
    private val contentResolver: ContentResolver,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : MemberCardImagePreparer {

    override suspend fun prepare(sourceUri: String, target: File) {
        withContext(ioDispatcher) {
            try {
                copy(sourceUri, target)
                ensureActive()
                reduceIfNeeded(target)
            } catch (e: CancellationException) {
                target.delete()
                throw e
            } catch (e: UnreadableImageException) {
                target.delete()
                throw e
            } catch (e: IOException) {
                target.delete()
                throw e
            }
        }
    }

    /** Copies the source into [target]. Failures reading the source are unreadable; failures writing are IOException. */
    private fun copy(sourceUri: String, target: File) {
        val input = openSource(sourceUri)
        try {
            target.outputStream().use { output ->
                val buffer = ByteArray(COPY_BUFFER_BYTES)
                while (true) {
                    val read = try {
                        input.read(buffer)
                    } catch (e: IOException) {
                        throw UnreadableImageException(e)
                    } catch (e: SecurityException) {
                        throw UnreadableImageException(e)
                    }
                    if (read < 0) break
                    output.write(buffer, 0, read)
                }
            }
        } finally {
            try {
                input.close()
            } catch (_: IOException) {
                // Nothing to recover from a failed close of a read-only stream.
            }
        }
    }

    // Uri.parse as in contracts.md 4c: androidx.core (KTX) is not a dependency of :data and none is added.
    @Suppress("UseKtx")
    private fun openSource(sourceUri: String): InputStream {
        val stream = try {
            contentResolver.openInputStream(Uri.parse(sourceUri))
        } catch (e: IOException) { // includes FileNotFoundException
            throw UnreadableImageException(e)
        } catch (e: SecurityException) {
            throw UnreadableImageException(e)
        } catch (e: IllegalArgumentException) {
            throw UnreadableImageException(e)
        }
        return stream ?: throw UnreadableImageException()
    }

    private fun reduceIfNeeded(target: File) {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(target.path, bounds)
        if (!hasValidDimensions(bounds.outWidth, bounds.outHeight)) throw UnreadableImageException()

        val sampleSize = sampleSizeFor(bounds.outWidth, bounds.outHeight)
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        // Also decoded with sampleSize 1, to validate that the file is not damaged.
        val bitmap = BitmapFactory.decodeFile(target.path, options) ?: throw UnreadableImageException()
        try {
            // Within the limits: the copy is the stored image, with no recompression.
            if (sampleSize > 1) writeReducedPng(bitmap, target)
        } finally {
            bitmap.recycle()
        }
    }

    private fun writeReducedPng(bitmap: Bitmap, target: File) {
        val reduced = File(target.parentFile, target.name + REDUCED_SUFFIX)
        try {
            val written = reduced.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, it) }
            if (!written) throw IOException("Could not write the reduced image")
            if (!reduced.renameTo(target)) throw IOException("Could not replace the copy with the reduced image")
        } finally {
            reduced.delete()
        }
    }

    private companion object {
        const val COPY_BUFFER_BYTES = 8 * 1024
        const val PNG_QUALITY = 100
        const val REDUCED_SUFFIX = ".reduced"
    }
}
