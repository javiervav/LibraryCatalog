package com.javiervav.librarycatalog.data.datasource.local

import java.io.File

/**
 * Fake preparer: writes [content] into the target, or throws [failure] (after writing a partial file
 * when [writeBeforeFailing] is set, to simulate a leftover). Records every call.
 */
internal class FakeMemberCardImagePreparer : MemberCardImagePreparer {
    var content: String = "image"
    var failure: Throwable? = null
    var writeBeforeFailing: Boolean = false
    val calls = mutableListOf<Pair<String, File>>()

    override suspend fun prepare(sourceUri: String, target: File) {
        calls += sourceUri to target
        val error = failure
        if (error != null) {
            if (writeBeforeFailing) target.writeText("partial")
            throw error
        }
        target.writeText(content)
    }
}
