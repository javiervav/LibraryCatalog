package com.javiervav.librarycatalog.data.cover

import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNotSame
import kotlin.test.assertSame

class GifApplicationExtensionsTest {

    private fun assertUnchanged(input: ByteArray) {
        assertSame(input, stripGifApplicationExtensions(input))
    }

    private fun payload(size: Int) = ByteArray(size) { (it % 251).toByte() }

    @Test
    fun `real-like gif loses its four application extensions and nothing else`() {
        val sizes = listOf(15, 700, 1_200, 3_000)
        val ids = listOf("ImageMagick", "MGK8BIM0000", "MGKIPTC0000", "ICCRGBG1012")
        val base = SyntheticGif().graphicControl().image().trailer().build()
        val gif = SyntheticGif().apply { ids.zip(sizes).forEach { (id, n) -> application(id, payload(n)) } }
            .graphicControl().image().trailer().build()

        val result = stripGifApplicationExtensions(gif)

        assertNotSame(gif, result)
        assertEquals(gif.size - sizes.sumOf { SyntheticGif.applicationSize(it) }, result.size)
        assertContentEquals(base, result)
        assertNotNull(ImageIO.read(result.inputStream()))
        assertEquals(2, ImageIO.read(result.inputStream()).width)
    }

    @Test
    fun `gif without application extensions is the same array`() {
        assertUnchanged(SyntheticGif().graphicControl().comment("hi").image().trailer().build())
    }

    @Test
    fun `GIF87a without extensions is the same array`() {
        assertUnchanged(SyntheticGif(version = "GIF87a").image().trailer().build())
    }

    @Test
    fun `application extension after the image is removed`() {
        val base = SyntheticGif().image().trailer().build()
        val gif = SyntheticGif().image().application("ImageMagick", payload(20)).trailer().build()
        assertContentEquals(base, stripGifApplicationExtensions(gif))
    }

    @Test
    fun `bytes after the trailer are kept`() {
        val tail = byteArrayOf(1, 2, 3, 0x21, 0xFF.toByte())
        val base = SyntheticGif().image().trailer().raw(tail).build()
        val gif = SyntheticGif().application("ImageMagick", payload(5)).image().trailer().raw(tail).build()
        assertContentEquals(base, stripGifApplicationExtensions(gif))
    }

    @Test
    fun `local colour table and lzw data are intact`() {
        val base = SyntheticGif().image(localTable = true).trailer().build()
        val gif = SyntheticGif().application("ICCRGBG1012", payload(300)).image(localTable = true).trailer().build()
        val result = stripGifApplicationExtensions(gif)
        assertContentEquals(base, result)
        assertNotNull(ImageIO.read(result.inputStream()))
    }

    @Test
    fun `gif without global colour table is walked the same`() {
        val base = SyntheticGif(globalTable = false).image(localTable = true).trailer().build()
        val gif = SyntheticGif(globalTable = false).application("ImageMagick", payload(10))
            .image(localTable = true).trailer().build()
        assertContentEquals(base, stripGifApplicationExtensions(gif))
    }

    @Test
    fun `animated gif loses NETSCAPE2_0 and keeps frames and their graphic controls`() {
        val base = SyntheticGif().graphicControl().image().graphicControl().image().trailer().build()
        val gif = SyntheticGif().netscapeLoop().graphicControl().image().graphicControl().image().trailer().build()
        assertContentEquals(base, stripGifApplicationExtensions(gif))
    }

    @Test
    fun `not a gif is the same array`() {
        assertUnchanged(byteArrayOf(0x89.toByte(), 'P'.code.toByte(), 'N'.code.toByte(), 'G'.code.toByte()) + ByteArray(40))
        assertUnchanged(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte()) + ByteArray(40))
        assertUnchanged(ByteArray(0))
        assertUnchanged("GIF89".toByteArray())
        assertUnchanged(SyntheticGif().build().copyOf(12))
    }

    @Test
    fun `gif with a wrong version is the same array`() {
        assertUnchanged(SyntheticGif(version = "GIF90a").application("ImageMagick").image().trailer().build())
    }

    @Test
    fun `truncated gif is the same array`() {
        val full = SyntheticGif().application("ImageMagick", payload(40)).image().trailer().build()
        // Cut inside the application extension, inside the lzw data and just before the trailer.
        val inExtension = 13 + 6 + 10
        val inLzw = full.size - 3
        val noTrailer = full.size - 1
        for (cut in listOf(inExtension, inLzw, noTrailer)) assertUnchanged(full.copyOf(cut))
        for (cut in 0 until full.size) assertUnchanged(full.copyOf(cut))
    }

    @Test
    fun `announced global table longer than the array is the same array`() {
        val gif = SyntheticGif(globalTable = false).build()
        gif[10] = 0xF7.toByte() // global table of 256 colours announced, none present
        assertUnchanged(gif)
    }

    @Test
    fun `sub-block length past the end is the same array`() {
        val gif = SyntheticGif().raw(byteArrayOf(0x21, 0xFF.toByte(), 11)).raw("ImageMagick".toByteArray())
            .raw(byteArrayOf(200.toByte(), 1, 2, 3)).build()
        assertUnchanged(gif)
    }

    @Test
    fun `unknown block byte is the same array`() {
        assertUnchanged(SyntheticGif().application("ImageMagick").raw(byteArrayOf(0x00)).image().trailer().build())
    }
}
