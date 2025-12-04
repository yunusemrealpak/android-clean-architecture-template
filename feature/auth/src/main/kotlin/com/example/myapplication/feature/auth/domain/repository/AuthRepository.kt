package com.example.myapplication.feature.auth.domain.repository

import com.example.myapplication.core.common.result.Result
import com.example.myapplication.feature.auth.domain.model.AuthSession
import com.example.myapplication.feature.auth.domain.model.Credentials
import com.example.myapplication.feature.auth.domain.model.RegistrationData
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for authentication operations.
 * Implementation details are hidden from domain layer.
 */
interface AuthRepository {

    /**
     * Login with email and password
     */
    suspend fun login(credentials: Credentials): Result<AuthSession>

    /**
     * Register a new user
     */
    suspend fun register(data: RegistrationData): Result<AuthSession>

    /**
     * Logout current user
     */
    suspend fun logout(): Result<Unit>

    /**
     * Get current auth session
     */
    fun getAuthSession(): Flow<AuthSession?>

    /**
     * Check if user is authenticated
     */
    suspend fun isAuthenticated(): Boolean

    /**
     * Refresh the current session token
     */
    suspend fun refreshToken(): Result<AuthSession>
}
