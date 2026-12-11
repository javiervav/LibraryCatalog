package com.javiervav.librarycatalog.data.datasource.local

import java.io.File
import java.io.IOException
import java.util.UUID
import javax.inject.Inject

/** [MemberCardImageStore] on plain files. Every file written gets a new random name and is never overwritten. */
internal class FileMemberCardImageStore @Inject constructor(
    private val directories: MemberCardDirectories,
) : MemberCardImageStore {

    override fun newPendingFile(): File {
        val pending = directories.pending
        ensureDirectory(pending)
        pending.listFiles()?.forEach { it.deleteRecursively() }
        return File(pending, newName())
    }

    override fun promote(pending: File): String {
        ensureDirectory(directories.cards)
        val name = newName()
        if (!pending.renameTo(File(directories.cards, name))) {
            throw IOException("Could not move the prepared image into the cards directory")
        }
        return name
    }

    override fun cardFile(fileName: String): File = File(directories.cards, fileName)

    override fun delete(fileName: String) {
        cardFile(fileName).delete()
    }

    override fun deleteUnreferenced(referenced: Set<String>, keep: File?) {
        directories.cards.listFiles()?.forEach { file ->
            if (file.name !in referenced) file.deleteRecursively()
        }
        val keepPath = keep?.absoluteFile
        directories.pending.listFiles()?.forEach { file ->
            if (file.absoluteFile != keepPath) file.deleteRecursively()
        }
    }

    private fun ensureDirectory(directory: File) {
        if (!directory.isDirectory && !directory.mkdirs() && !directory.isDirectory) {
            throw IOException("Could not create the directory ${directory.name}")
        }
    }

    private fun newName(): String = UUID.randomUUID().toString()
}
