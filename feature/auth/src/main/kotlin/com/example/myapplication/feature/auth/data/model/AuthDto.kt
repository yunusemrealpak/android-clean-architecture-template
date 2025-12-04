package com.example.myapplication.feature.auth.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Login request DTO
 */
@JsonClass(generateAdapter = true)
data class LoginRequest(
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String,
)

/**
 * Register request DTO
 */
@JsonClass(generateAdapter = true)
data class RegisterRequest(
    @Json(name = "name") val name: String,
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String,
)

/**
 * Auth response DTO from API
 */
@JsonClass(generateAdapter = true)
data class AuthResponseDto(
    @Json(name = "user_id") val userId: String,
    @Json(name = "access_token") val accessToken: String,
    @Json(name = "refresh_token") val refreshToken: String,
    @Json(name = "expires_in") val expiresIn: Long, // seconds
)

/**
 * Refresh token request DTO
 */
@JsonClass(generateAdapter = true)
data class RefreshTokenRequest(
    @Json(name = "refresh_token") val refreshToken: String,
)

/**
 * Local auth session entity for DataStore/SharedPreferences
 */
data class AuthSessionEntity(
    val userId: String,
    val accessToken: String,
    val refreshToken: String,
    val expiresAt: Long,
)
