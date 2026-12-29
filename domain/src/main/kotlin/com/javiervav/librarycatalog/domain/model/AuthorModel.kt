package com.javiervav.librarycatalog.domain.model

/** [name] is the catalog heading without the role, e.g. "Rushdie, Salman (1947- )". */
data class AuthorModel(val id: AuthorId, val name: String)
