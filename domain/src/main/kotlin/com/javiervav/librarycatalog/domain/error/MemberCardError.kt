package com.javiervav.librarycatalog.domain.error

sealed interface MemberCardError {
    /** The chosen file is not an image, is damaged or cannot be read (also: no permission). */
    data object ImageUnreadable : MemberCardError

    /** There are already MemberCardRules.MAX_CARDS cards. */
    data object LimitReached : MemberCardError

    /** Blank, or longer than MAX_NAME_LENGTH after trimming. */
    data object InvalidName : MemberCardError

    /** The card no longer exists. */
    data object NotFound : MemberCardError

    /** The app's own copy could not be written (for example, storage full). */
    data object StorageFailed : MemberCardError
}
