package com.javiervav.librarycatalog.presentation.detail

/** The layer shows only if requested, over a loaded detail whose book has a cover key. */
internal fun isCoverOverlayShown(requested: Boolean, load: DetailLoadUIState): Boolean =
    requested && load is DetailLoadUIState.Content &&
        (load.book.coverIsbn != null || load.book.localCoverId != null)
