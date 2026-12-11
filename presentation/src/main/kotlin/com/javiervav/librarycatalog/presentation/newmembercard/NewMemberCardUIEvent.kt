package com.javiervav.librarycatalog.presentation.newmembercard

sealed interface NewMemberCardUIEvent {
    /** "Cambiar imagen" or "Elegir otra imagen", after the picker returns a URI (ADR-042). */
    data class ChangeImage(val sourceUri: String) : NewMemberCardUIEvent

    /** "Guardar" with the text of the field. */
    data class Save(val name: String) : NewMemberCardUIEvent

    /** "Entendido", tap outside or back on the "No se pudo guardar" dialog. */
    data object NoSpaceDialogDismissed : NewMemberCardUIEvent
}
