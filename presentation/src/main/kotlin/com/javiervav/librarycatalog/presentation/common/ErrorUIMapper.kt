package com.javiervav.librarycatalog.presentation.common

import com.javiervav.librarycatalog.domain.error.CatalogError

internal fun CatalogError.toUIModel(): ErrorUIModel = when (this) {
    CatalogError.Network -> ErrorUIModel.NoConnection
    CatalogError.Source -> ErrorUIModel.ServiceUnavailable
    // Only to keep the when exhaustive: search never gets NotFound and detail and favorites
    // handle it before calling this mapper (ADR-033).
    CatalogError.NotFound -> ErrorUIModel.ServiceUnavailable
}
