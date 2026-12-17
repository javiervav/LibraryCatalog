package com.javiervav.librarycatalog

import android.app.Application
import android.content.Context
import coil3.ImageLoader
import coil3.SingletonImageLoader
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class LibraryCatalogApplication : Application(), SingletonImageLoader.Factory {

    // Lazy: the loader (and its HTTP client) is only built when the first cover is drawn.
    @Inject
    lateinit var imageLoader: dagger.Lazy<ImageLoader>

    override fun newImageLoader(context: Context): ImageLoader = imageLoader.get()
}
