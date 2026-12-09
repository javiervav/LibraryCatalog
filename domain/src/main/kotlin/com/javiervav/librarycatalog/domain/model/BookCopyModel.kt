package com.javiervav.librarycatalog.domain.model

/** One physical copy of a book. */
data class BookCopyModel(
    val status: CopyStatusModel,
    /** Call number, e.g. "N RUSH qui". Required by the user to find the book. */
    val callNumber: String?,
    /** Shelving location (room), e.g. "Sala préstamo". Required by the user. */
    val location: String?,
)
