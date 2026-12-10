package com.javiervav.librarycatalog.domain.error

sealed interface CatalogError {
    /** No connection or timeout (IOException, ADR-005; default timeouts, ADR-023). Shown as "sin conexión". */
    data object Network : CatalogError

    /** HTTP not 2xx or unexpected HTML (ADR-001/ADR-005). Shown as "fallo del servicio". */
    data object Source : CatalogError

    /** The record no longer exists: opac-detail.pl redirects to errors/404.pl (ADR-033). */
    data object NotFound : CatalogError
}
