package com.example.myapplication.core.common.extension

import com.example.myapplication.core.common.result.AppException
import com.example.myapplication.core.common.result.Result
import com.example.myapplication.core.common.result.toAppException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.retryWhen

/**
 * Wraps Flow emissions in Result type
 */
fun <T> Flow<T>.asResult(): Flow<Result<T>> {
    return this
        .map<T, Result<T>> { Result.Success(it) }
        .onStart { emit(Result.Loading) }
        .catch { emit(Result.Error(it.toAppException())) }
}

/**
 * Catches exceptions and converts them to AppException
 */
fun <T> Flow<T>.catchAsAppException(
    onError: suspend (AppException) -> Unit = {},
): Flow<T> {
    return catch { throwable ->
        onError(throwable.toAppException())
    }
}

/**
 * Retries flow with exponential backoff
 */
fun <T> Flow<T>.retryWithExponentialBackoff(
    maxRetries: Int = 3,
    initialDelayMillis: Long = 1000,
    maxDelayMillis: Long = 10000,
    factor: Double = 2.0,
    shouldRetry: (Throwable) -> Boolean = { true },
): Flow<T> {
    var currentDelay = initialDelayMillis

    return retryWhen { cause, attempt ->
        if (attempt < maxRetries && shouldRetry(cause)) {
            delay(currentDelay)
            currentDelay = (currentDelay * factor).toLong().coerceAtMost(maxDelayMillis)
            true
        } else {
            false
        }
    }
}

/**
 * Maps successful Result to another type
 */
fun <T, R> Flow<Result<T>>.mapSuccess(transform: suspend (T) -> R): Flow<Result<R>> {
    return map { result ->
        when (result) {
            is Result.Success -> Result.Success(transform(result.data))
            is Result.Error -> result
            is Result.Loading -> Result.Loading
        }
    }
}
