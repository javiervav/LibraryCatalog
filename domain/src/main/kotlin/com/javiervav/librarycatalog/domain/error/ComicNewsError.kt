package com.javiervav.librarycatalog.domain.error

sealed interface ComicNewsError {
    /** No connection or timeout. */
    data object Network : ComicNewsError

    /** HTTP not 2xx or unexpected content. */
    data object Source : ComicNewsError

    /** The OPAC says the list does not exist or is no longer public. */
    data object ListUnavailable : ComicNewsError
}
