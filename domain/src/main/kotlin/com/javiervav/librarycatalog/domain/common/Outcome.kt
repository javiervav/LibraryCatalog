package com.javiervav.librarycatalog.domain.common

/** Result of an operation that can fail with a known error of its domain (ADR-011). */
sealed interface Outcome<out T, out E> {
    data class Success<out T>(val value: T) : Outcome<T, Nothing>
    data class Failure<out E>(val error: E) : Outcome<Nothing, E>
}
