package com.javiervav.librarycatalog.presentation.common

sealed interface ErrorUIModel {
    /** Design: "Sin conexión". */
    data object NoConnection : ErrorUIModel

    /** Design: "El catálogo no responde". */
    data object ServiceUnavailable : ErrorUIModel
}
