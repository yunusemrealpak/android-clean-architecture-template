package com.example.myapplication.core.network.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Generic API response wrapper.
 *
 * Adjust this based on your actual API response format.
 */
@JsonClass(generateAdapter = true)
data class ApiResponse<T>(
    @Json(name = "data") val data: T?,
    @Json(name = "message") val message: String?,
    @Json(name = "status") val status: String?,
    @Json(name = "code") val code: Int?,
)

/**
 * Paginated API response wrapper.
 */
@JsonClass(generateAdapter = true)
data class PaginatedResponse<T>(
    @Json(name = "data") val data: List<T>,
    @Json(name = "page") val page: Int,
    @Json(name = "total_pages") val totalPages: Int,
    @Json(name = "total_items") val totalItems: Int,
    @Json(name = "has_next") val hasNext: Boolean,
)

/**
 * Error response from API.
 */
@JsonClass(generateAdapter = true)
data class ErrorResponse(
    @Json(name = "message") val message: String?,
    @Json(name = "code") val code: String?,
    @Json(name = "errors") val errors: List<FieldError>?,
)

/**
 * Field-specific error.
 */
@JsonClass(generateAdapter = true)
data class FieldError(
    @Json(name = "field") val field: String,
    @Json(name = "message") val message: String,
)
