package com.example.myapplication.feature.auth.data.repository

import com.example.myapplication.core.common.result.AppException
import com.example.myapplication.core.common.result.Result
import com.example.myapplication.feature.auth.data.datasource.AuthLocalDataSource
import com.example.myapplication.feature.auth.data.datasource.AuthRemoteDataSource
import com.example.myapplication.feature.auth.data.mapper.toDomain
import com.example.myapplication.feature.auth.data.mapper.toEntity
import com.example.myapplication.feature.auth.data.mapper.toLoginRequest
import com.example.myapplication.feature.auth.data.mapper.toRegisterRequest
import com.example.myapplication.feature.auth.data.model.RefreshTokenRequest
import com.example.myapplication.feature.auth.domain.model.AuthSession
import com.example.myapplication.feature.auth.domain.model.Credentials
import com.example.myapplication.feature.auth.domain.model.RegistrationData
import com.example.myapplication.feature.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of AuthRepository.
 * Coordinates between remote and local data sources.
 */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val remoteDataSource: AuthRemoteDataSource,
    private val localDataSource: AuthLocalDataSource,
) : AuthRepository {

    override suspend fun login(credentials: Credentials): Result<AuthSession> {
        return when (val result = remoteDataSource.login(credentials.toLoginRequest())) {
            is Result.Success -> {
                val session = result.data.toDomain()
                localDataSource.saveAuthSession(session.toEntity())
                Timber.d("Login successful for user: ${session.userId}")
                Result.Success(session)
            }
            is Result.Error -> {
                Timber.e("Login failed: ${result.exception.message}")
                result
            }
            is Result.Loading -> Result.Loading
        }
    }

    override suspend fun register(data: RegistrationData): Result<AuthSession> {
        return when (val result = remoteDataSource.register(data.toRegisterRequest())) {
            is Result.Success -> {
                val session = result.data.toDomain()
                localDataSource.saveAuthSession(session.toEntity())
                Timber.d("Registration successful for user: ${session.userId}")
                Result.Success(session)
            }
            is Result.Error -> {
                Timber.e("Registration failed: ${result.exception.message}")
                result
            }
            is Result.Loading -> Result.Loading
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            // Clear local session first
            localDataSource.clearAuthSession()

            // Optionally notify server
            remoteDataSource.logout()

            Timber.d("Logout successful")
            Result.Success(Unit)
        } catch (e: Exception) {
            Timber.e(e, "Logout failed")
            Result.Error(AppException.Unknown(e.message ?: "Logout failed", e))
        }
    }

    override fun getAuthSession(): Flow<AuthSession?> {
        return localDataSource.getAuthSession().map { entity ->
            entity?.toDomain()
        }
    }

    override suspend fun isAuthenticated(): Boolean {
        val session = localDataSource.getAuthSession().first()
        return session != null && session.expiresAt > System.currentTimeMillis()
    }

    override suspend fun refreshToken(): Result<AuthSession> {
        val currentSession = localDataSource.getAuthSession().first()
            ?: return Result.Error(AppException.Business.SessionExpired())

        return when (val result = remoteDataSource.refreshToken(
            RefreshTokenRequest(currentSession.refreshToken)
        )) {
            is Result.Success -> {
                val newSession = result.data.toDomain()
                localDataSource.saveAuthSession(newSession.toEntity())
                Timber.d("Token refresh successful")
                Result.Success(newSession)
            }
            is Result.Error -> {
                Timber.e("Token refresh failed: ${result.exception.message}")
                // Clear session on refresh failure
                localDataSource.clearAuthSession()
                result
            }
            is Result.Loading -> Result.Loading
        }
    }
}
