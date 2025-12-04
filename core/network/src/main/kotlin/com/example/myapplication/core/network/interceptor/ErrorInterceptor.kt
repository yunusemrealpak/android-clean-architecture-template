package com.example.myapplication.core.network.interceptor

import com.example.myapplication.core.common.result.AppException
import okhttp3.Interceptor
import okhttp3.Response
import timber.log.Timber
import java.net.HttpURLConnection
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Interceptor for handling HTTP error responses.
 *
 * Converts HTTP error codes to appropriate AppException types.
 */
@Singleton
class ErrorInterceptor @Inject constructor() : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        if (!response.isSuccessful) {
            Timber.e("HTTP Error: ${response.code} - ${response.message}")

            val exception = when (response.code) {
                HttpURLConnection.HTTP_UNAUTHORIZED -> {
                    AppException.Network.Unauthorized()
                }
                HttpURLConnection.HTTP_NOT_FOUND -> {
                    AppException.Network.NotFound()
                }
                in 400..499 -> {
                    AppException.Network.ClientError(
                        code = response.code,
                        message = parseErrorMessage(response) ?: "Client error: ${response.code}"
                    )
                }
                in 500..599 -> {
                    AppException.Network.ServerError(
                        code = response.code,
                        message = parseErrorMessage(response) ?: "Server error: ${response.code}"
                    )
                }
                else -> {
                    AppException.Unknown("HTTP Error: ${response.code}")
                }
            }

            throw exception
        }

        return response
    }

    private fun parseErrorMessage(response: Response): String? {
        return try {
            // Try to extract error message from response body
            // This is a simplified version - adjust based on your API error format
            response.peekBody(Long.MAX_VALUE).string()
        } catch (e: Exception) {
            Timber.w(e, "Failed to parse error response body")
            null
        }
    }
}
