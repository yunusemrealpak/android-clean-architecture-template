package com.example.myapplication.feature.auth.domain.model

/**
 * Domain model for authentication credentials
 */
data class Credentials(
    val email: String,
    val password: String,
)

/**
 * Domain model for registration data
 */
data class RegistrationData(
    val name: String,
    val email: String,
    val password: String,
)

/**
 * Domain model for authenticated user session
 */
data class AuthSession(
    val userId: String,
    val accessToken: String,
    val refreshToken: String,
    val expiresAt: Long,
) {
    val isExpired: Boolean
        get() = System.currentTimeMillis() > expiresAt
}

/**
 * Domain model for auth state
 */
sealed interface AuthState {
    data object Unauthenticated : AuthState
    data object Loading : AuthState
    data class Authenticated(val session: AuthSession) : AuthState
    data class Error(val message: String) : AuthState
}
