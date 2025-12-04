package com.example.myapplication.core.network.interceptor

import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Interceptor for adding authentication headers to requests.
 *
 * This interceptor retrieves the current auth token and adds it to the request headers.
 * Token management should be handled by a separate AuthTokenProvider.
 */
@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenProvider: AuthTokenProvider,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Skip auth header for certain endpoints
        if (originalRequest.header(NO_AUTH_HEADER) != null) {
            val newRequest = originalRequest.newBuilder()
                .removeHeader(NO_AUTH_HEADER)
                .build()
            return chain.proceed(newRequest)
        }

        val token = tokenProvider.getAccessToken()

        return if (token != null) {
            val authenticatedRequest = originalRequest.newBuilder()
                .header(AUTHORIZATION_HEADER, "$BEARER_PREFIX$token")
                .build()
            chain.proceed(authenticatedRequest)
        } else {
            chain.proceed(originalRequest)
        }
    }

    companion object {
        private const val AUTHORIZATION_HEADER = "Authorization"
        private const val BEARER_PREFIX = "Bearer "
        const val NO_AUTH_HEADER = "No-Auth"
    }
}

/**
 * Interface for providing authentication tokens.
 * Implement this interface to provide token management functionality.
 */
interface AuthTokenProvider {
    fun getAccessToken(): String?
    fun getRefreshToken(): String?
    suspend fun refreshToken(): String?
    fun clearTokens()
}
