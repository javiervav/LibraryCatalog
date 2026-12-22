package com.javiervav.librarycatalog.data.cover

import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Cover URLs that failed during this process run (ADR-048, point 8): they are not requested
 * again until the process dies. Thread-safe; never persisted.
 */
@Singleton
internal class FailedCoverUrls @Inject constructor() {

    private val urls: MutableSet<String> = ConcurrentHashMap.newKeySet()

    fun contains(url: String): Boolean = urls.contains(url)

    fun add(url: String) {
        urls.add(url)
    }
}
