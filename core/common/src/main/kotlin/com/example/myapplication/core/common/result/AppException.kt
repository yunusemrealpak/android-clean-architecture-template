package com.example.myapplication.core.common.result

import java.io.IOException

/**
 * Application-wide exception types.
 *
 * Provides a unified way to handle errors across different layers of the application.
 */
sealed class AppException(
    override val message: String,
    override val cause: Throwable? = null,
) : Exception(message, cause) {

    // Network Exceptions
    sealed class Network(message: String, cause: Throwable? = null) : AppException(message, cause) {
        data class NoConnection(override val cause: Throwable? = null) :
            Network("No internet connection", cause)

        data class Timeout(override val cause: Throwable? = null) :
            Network("Connection timed out", cause)

        data class ServerError(
            val code: Int,
            override val message: String = "Server error occurred",
        ) : Network(message)

        data class ClientError(
            val code: Int,
            override val message: String = "Client error occurred",
        ) : Network(message)

        data class Unauthorized(override val message: String = "Unauthorized access") :
            Network(message)

        data class NotFound(override val message: String = "Resource not found") :
            Network(message)
    }

    // Local Storage Exceptions
    sealed class Local(message: String, cause: Throwable? = null) : AppException(message, cause) {
        data class DatabaseError(
            override val message: String = "Database error occurred",
            override val cause: Throwable? = null,
        ) : Local(message, cause)

        data class FileNotFound(
            override val message: String = "File not found",
        ) : Local(message)

        data class PermissionDenied(
            override val message: String = "Permission denied",
        ) : Local(message)
    }

    // Validation Exceptions
    sealed class Validation(message: String) : AppException(message) {
        data class InvalidInput(
            override val message: String = "Invalid input",
            val field: String? = null,
        ) : Validation(message)

        data class EmptyField(
            val field: String,
        ) : Validation("$field cannot be empty")
    }

    // Business Logic Exceptions
    sealed class Business(message: String) : AppException(message) {
        data class UserNotFound(
            override val message: String = "User not found",
        ) : Business(message)

        data class SessionExpired(
            override val message: String = "Session has expired",
        ) : Business(message)

        data class OperationNotAllowed(
            override val message: String = "Operation not allowed",
        ) : Business(message)
    }

    // Generic Exception
    data class Unknown(
        override val message: String = "An unknown error occurred",
        override val cause: Throwable? = null,
    ) : AppException(message, cause)
}

/**
 * Extension function to convert standard exceptions to AppException
 */
fun Throwable.toAppException(): AppException {
    return when (this) {
        is AppException -> this
        is IOException -> AppException.Network.NoConnection(this)
        is java.net.SocketTimeoutException -> AppException.Network.Timeout(this)
        is java.net.UnknownHostException -> AppException.Network.NoConnection(this)
        else -> AppException.Unknown(message ?: "Unknown error", this)
    }
}
