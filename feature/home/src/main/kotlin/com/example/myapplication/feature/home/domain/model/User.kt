package com.example.myapplication.feature.home.domain.model

import java.util.Date

/**
 * Domain model for User.
 *
 * This is the clean domain representation of a user, independent of
 * data sources (API models, database entities).
 */
data class User(
    val id: String,
    val email: String,
    val name: String,
    val avatarUrl: String?,
    val createdAt: Date,
    val updatedAt: Date,
) {
    val initials: String
        get() = name.split(" ")
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")

    val displayName: String
        get() = name.ifBlank { email.substringBefore("@") }
}
