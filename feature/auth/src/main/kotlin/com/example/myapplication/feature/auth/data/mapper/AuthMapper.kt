package com.example.myapplication.feature.auth.data.mapper

import com.example.myapplication.feature.auth.data.model.AuthResponseDto
import com.example.myapplication.feature.auth.data.model.AuthSessionEntity
import com.example.myapplication.feature.auth.data.model.LoginRequest
import com.example.myapplication.feature.auth.data.model.RegisterRequest
import com.example.myapplication.feature.auth.domain.model.AuthSession
import com.example.myapplication.feature.auth.domain.model.Credentials
import com.example.myapplication.feature.auth.domain.model.RegistrationData

/**
 * Mapper functions for Auth feature
 */

// Domain -> Data (Request DTOs)
fun Credentials.toLoginRequest(): LoginRequest {
    return LoginRequest(
        email = email,
        password = password,
    )
}

fun RegistrationData.toRegisterRequest(): RegisterRequest {
    return RegisterRequest(
        name = name,
        email = email,
        password = password,
    )
}

// Data -> Domain (Response DTOs)
fun AuthResponseDto.toDomain(): AuthSession {
    return AuthSession(
        userId = userId,
        accessToken = accessToken,
        refreshToken = refreshToken,
        expiresAt = System.currentTimeMillis() + (expiresIn * 1000),
    )
}

// Entity <-> Domain
fun AuthSessionEntity.toDomain(): AuthSession {
    return AuthSession(
        userId = userId,
        accessToken = accessToken,
        refreshToken = refreshToken,
        expiresAt = expiresAt,
    )
}

fun AuthSession.toEntity(): AuthSessionEntity {
    return AuthSessionEntity(
        userId = userId,
        accessToken = accessToken,
        refreshToken = refreshToken,
        expiresAt = expiresAt,
    )
}
