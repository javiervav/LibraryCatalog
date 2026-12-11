package com.javiervav.librarycatalog.data.datasource.local

import java.io.File

/** Where the files live. Built by the @Module from `context.noBackupFilesDir` (ADR-041). */
internal data class MemberCardDirectories(val cards: File, val pending: File)

/** Private image files. `java.io` only: tested in the JVM with a temporary folder. */
internal interface MemberCardImageStore {
    /** Empties [MemberCardDirectories.pending] and returns a new, unique file there (not created). */
    fun newPendingFile(): File

    /** Moves [pending] into the cards directory under a new unique name; returns that name. Throws IOException. */
    fun promote(pending: File): String

    fun cardFile(fileName: String): File

    /** Idempotent. */
    fun delete(fileName: String)

    /** Deletes the files of the cards directory not in [referenced], and every pending file except [keep]. */
    fun deleteUnreferenced(referenced: Set<String>, keep: File? = null)
}
