package com.javiervav.librarycatalog.presentation.newmembercard

sealed interface NewMemberCardImageUIModel {
    /** Step 5: indicator and "Preparando la imagen…". */
    data object Preparing : NewMemberCardImageUIModel

    /** Preview of the app's prepared copy. */
    data class Ready(val path: String) : NewMemberCardImageUIModel

    /** Step 6: "No se pudo abrir esa imagen…" with "Elegir otra imagen". */
    data object Unreadable : NewMemberCardImageUIModel
}

data class NewMemberCardUIState(
    val image: NewMemberCardImageUIModel = NewMemberCardImageUIModel.Preparing,
    /** Names of the saved cards, for the default "Tarjeta N"; null until the first emission. */
    val existingNames: List<String>? = null,
    val isSaving: Boolean = false,
    /** Saved: the screen calls onSaved() once. */
    val isSaved: Boolean = false,
    /** "Máximo de tarjetas" (state 7) if the limit is reached on save; "Entendido" closes the screen. */
    val showLimitDialog: Boolean = false,
    /** Design 6, case (a): dialog "No se pudo guardar" (no space); "Entendido" keeps the screen. */
    val showNoSpaceDialog: Boolean = false,
)
