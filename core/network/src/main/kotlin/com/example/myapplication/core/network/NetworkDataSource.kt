package com.example.myapplication.core.network

import com.example.myapplication.core.common.result.AppException
import com.example.myapplication.core.common.result.Result
import com.example.myapplication.core.common.result.toAppException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import retrofit2.Response
import timber.log.Timber
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Base class for network data sources providing safe API call execution.
 */
abstract class NetworkDataSource(
    private val dispatcher: CoroutineDispatcher,
) {

    /**
     * Safely executes an API call and wraps the result.
     */
    protected suspend fun <T> safeApiCall(
        apiCall: suspend () -> T,
    ): Result<T> = withContext(dispatcher) {
        try {
            Result.Success(apiCall())
        } catch (e: Exception) {
            Timber.e(e, "API call failed")
            Result.Error(e.toNetworkException())
        }
    }

    /**
     * Safely executes an API call that returns a Response wrapper.
     */
    protected suspend fun <T> safeApiCallWithResponse(
        apiCall: suspend () -> Response<T>,
    ): Result<T> = withContext(dispatcher) {
        try {
            val response = apiCall()
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.Success(it)
                } ?: Result.Error(AppException.Network.ServerError(
                    code = response.code(),
                    message = "Empty response body"
                ))
            } else {
                Result.Error(response.toAppException())
            }
        } catch (e: Exception) {
            Timber.e(e, "API call failed")
            Result.Error(e.toNetworkException())
        }
    }

    private fun Throwable.toNetworkException(): AppException {
        return when (this) {
            is AppException -> this
            is UnknownHostException -> AppException.Network.NoConnection(this)
            is SocketTimeoutException -> AppException.Network.Timeout(this)
            is IOException -> AppException.Network.NoConnection(this)
            is HttpException -> {
                when (code()) {
                    401 -> AppException.Network.Unauthorized()
                    404 -> AppException.Network.NotFound()
                    in 400..499 -> AppException.Network.ClientError(code(), message())
                    in 500..599 -> AppException.Network.ServerError(code(), message())
                    else -> AppException.Unknown(message(), this)
                }
            }
            else -> AppException.Unknown(message ?: "Unknown network error", this)
        }
    }

    private fun <T> Response<T>.toAppException(): AppException {
        return when (code()) {
            401 -> AppException.Network.Unauthorized()
            404 -> AppException.Network.NotFound()
            in 400..499 -> AppException.Network.ClientError(code(), message())
            in 500..599 -> AppException.Network.ServerError(code(), message())
            else -> AppException.Unknown("HTTP Error: ${code()}")
        }
    }
}
