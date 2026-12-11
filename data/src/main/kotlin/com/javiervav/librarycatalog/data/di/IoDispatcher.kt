package com.javiervav.librarycatalog.data.di

import javax.inject.Qualifier

/** Qualifies the [kotlinx.coroutines.CoroutineDispatcher] used for blocking I/O such as image files. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class IoDispatcher
