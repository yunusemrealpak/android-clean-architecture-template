package com.example.myapplication.feature.auth.data.datasource

import com.example.myapplication.core.common.result.Result
import com.example.myapplication.feature.auth.data.model.AuthResponseDto
import com.example.myapplication.feature.auth.data.model.LoginRequest
import com.example.myapplication.feature.auth.data.model.RefreshTokenRequest
import com.example.myapplication.feature.auth.data.model.RegisterRequest
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Remote data source for authentication.
 * Handles API calls to auth endpoints.
 */
@Singleton
class AuthRemoteDataSource @Inject constructor(
    // private val authApi: AuthApi, // Uncomment when API is ready
) {

    suspend fun login(request: LoginRequest): Result<AuthResponseDto> {
        // TODO: Replace with actual API call
        // return safeApiCall { authApi.login(request) }

        // Mock implementation for development
        return Result.Success(
            AuthResponseDto(
                userId = "user_123",
                accessToken = "mock_access_token",
                refreshToken = "mock_refresh_token",
                expiresIn = 3600,
            )
        )
    }

    suspend fun register(request: RegisterRequest): Result<AuthResponseDto> {
        // TODO: Replace with actual API call
        // return safeApiCall { authApi.register(request) }

        // Mock implementation for development
        return Result.Success(
            AuthResponseDto(
                userId = "user_${System.currentTimeMillis()}",
                accessToken = "mock_access_token",
                refreshToken = "mock_refresh_token",
                expiresIn = 3600,
            )
        )
    }

    suspend fun refreshToken(request: RefreshTokenRequest): Result<AuthResponseDto> {
        // TODO: Replace with actual API call
        // return safeApiCall { authApi.refreshToken(request) }

        return Result.Success(
            AuthResponseDto(
                userId = "user_123",
                accessToken = "new_mock_access_token",
                refreshToken = "new_mock_refresh_token",
                expiresIn = 3600,
            )
        )
    }

    suspend fun logout(): Result<Unit> {
        // TODO: Call API to invalidate token on server if needed
        return Result.Success(Unit)
    }
}
