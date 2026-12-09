package com.javiervav.librarycatalog.domain.model

/** Status of a copy. */
sealed interface CopyStatusModel {
    data object Available : CopyStatusModel

    /** dueDate as the OPAC shows it (format not verified), or null if absent. */
    data class CheckedOut(val dueDate: String?) : CopyStatusModel

    /** Any other status (not for loan, in transit, lost...). Label as the OPAC shows it. */
    data class Unavailable(val label: String) : CopyStatusModel
}
