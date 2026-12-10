package com.javiervav.librarycatalog.data.datasource.remote

internal class SourceException(message: String, cause: Throwable? = null) :
    Exception(message, cause)

/** The OPAC redirected the detail request to errors/404.pl (ADR-033). */
internal class NotFoundException(message: String) : Exception(message)
