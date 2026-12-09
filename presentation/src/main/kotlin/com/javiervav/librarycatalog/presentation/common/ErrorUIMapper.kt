package com.javiervav.librarycatalog.presentation.common

import com.javiervav.librarycatalog.domain.error.CatalogError

internal fun CatalogError.toUIModel(): ErrorUIModel = when (this) {
    CatalogError.Network -> ErrorUIModel.NoConnection
    CatalogError.Source -> ErrorUIModel.ServiceUnavailable
}
