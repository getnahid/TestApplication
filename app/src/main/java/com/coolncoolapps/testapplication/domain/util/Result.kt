package com.coolncoolapps.testapplication.domain.util

/**
 * A discriminated union that wraps a successful outcome ([Success]) or a
 * failure ([Error]).  Using a sealed interface keeps it open for extension
 * (e.g. a Loading subtype) without adding a dependency on Arrow or any other
 * third-party library.
 */
sealed interface Result<out T> {
    data class Success<T>(val data: T) : Result<T>
    data class Error(val message: String, val cause: Throwable? = null) : Result<Nothing>
}

/** Runs [transform] on the wrapped value when this is [Result.Success]. */
inline fun <T, R> Result<T>.map(transform: (T) -> R): Result<R> = when (this) {
    is Result.Success -> Result.Success(transform(data))
    is Result.Error -> this
}

