package com.javiervav.librarycatalog.data.datasource.local

import java.io.File
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.rules.TemporaryFolder

class FileMemberCardImageStoreTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val directories by lazy {
        MemberCardDirectories(
            cards = File(folder.root, "member_cards"),
            pending = File(folder.root, "member_card_pending"),
        )
    }
    private val store by lazy { FileMemberCardImageStore(directories) }

    @Test
    fun newPendingFileEmptiesThePendingDirectoryAndReturnsAnUncreatedFile() {
        directories.pending.mkdirs()
        File(directories.pending, "old").writeText("x")

        val file = store.newPendingFile()

        assertEquals(directories.pending, file.parentFile)
        assertFalse(file.exists())
        assertEquals(0, directories.pending.listFiles()?.size)
    }

    @Test
    fun newPendingFileReturnsADifferentNameEachTime() {
        assertNotEquals(store.newPendingFile().name, store.newPendingFile().name)
    }

    @Test
    fun promoteMovesTheFileUnderANewNameAndTheOriginalDisappears() {
        val pending = store.newPendingFile().also { it.writeText("image") }

        val name = store.promote(pending)

        assertFalse(pending.exists())
        assertNotEquals(pending.name, name)
        assertEquals("image", store.cardFile(name).readText())
        assertEquals(directories.cards, store.cardFile(name).parentFile)
    }

    @Test
    fun promoteOfAMissingFileThrowsIOException() {
        assertFailsWith<IOException> { store.promote(File(directories.pending, "missing")) }
    }

    @Test
    fun deleteRemovesTheFileAndIsIdempotent() {
        val name = store.promote(store.newPendingFile().also { it.writeText("image") })

        store.delete(name)
        store.delete(name)
        store.delete("never-existed")

        assertFalse(store.cardFile(name).exists())
    }

    @Test
    fun deleteUnreferencedKeepsReferencedCardFilesAndTheKeptPendingFile() {
        val referenced = store.promote(store.newPendingFile().also { it.writeText("a") })
        val orphan = store.promote(store.newPendingFile().also { it.writeText("b") })
        val keep = store.newPendingFile().also { it.writeText("keep") }
        val otherPending = File(directories.pending, "other").also { it.writeText("c") }

        store.deleteUnreferenced(referenced = setOf(referenced), keep = keep)

        assertTrue(store.cardFile(referenced).exists())
        assertFalse(store.cardFile(orphan).exists())
        assertTrue(keep.exists())
        assertFalse(otherPending.exists())
    }

    @Test
    fun deleteUnreferencedWithoutKeepEmptiesThePendingDirectory() {
        val pending = store.newPendingFile().also { it.writeText("p") }

        store.deleteUnreferenced(referenced = emptySet())

        assertFalse(pending.exists())
    }

    @Test
    fun deleteUnreferencedWithoutDirectoriesDoesNothing() {
        store.deleteUnreferenced(referenced = emptySet())

        assertFalse(directories.cards.exists())
    }
}
