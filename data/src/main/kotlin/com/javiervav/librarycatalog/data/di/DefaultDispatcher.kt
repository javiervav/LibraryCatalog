package com.javiervav.librarycatalog.data.di

import javax.inject.Qualifier

/** Qualifies the [kotlinx.coroutines.CoroutineDispatcher] used for CPU-bound work such as HTML parsing. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class DefaultDispatcher
