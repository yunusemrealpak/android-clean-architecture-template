package com.example.myapplication.core.common.extension

import android.util.Patterns

/**
 * String extension functions for common operations
 */

fun String.isValidEmail(): Boolean {
    return isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(this).matches()
}

fun String.isValidPhone(): Boolean {
    return isNotBlank() && Patterns.PHONE.matcher(this).matches()
}

fun String.isValidUrl(): Boolean {
    return isNotBlank() && Patterns.WEB_URL.matcher(this).matches()
}

fun String.isValidPassword(minLength: Int = 8): Boolean {
    return length >= minLength
}

fun String.containsUpperCase(): Boolean = any { it.isUpperCase() }

fun String.containsLowerCase(): Boolean = any { it.isLowerCase() }

fun String.containsDigit(): Boolean = any { it.isDigit() }

fun String.containsSpecialChar(): Boolean = any { !it.isLetterOrDigit() }

fun String.isStrongPassword(minLength: Int = 8): Boolean {
    return length >= minLength &&
            containsUpperCase() &&
            containsLowerCase() &&
            containsDigit() &&
            containsSpecialChar()
}

fun String?.orEmpty(): String = this ?: ""

fun String?.orDefault(default: String): String = if (isNullOrBlank()) default else this

fun String.capitalizeFirstLetter(): String {
    return replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
}

fun String.toTitleCase(): String {
    return split(" ").joinToString(" ") { it.capitalizeFirstLetter() }
}

fun String.removeWhitespace(): String = replace("\\s".toRegex(), "")

fun String.truncate(maxLength: Int, suffix: String = "..."): String {
    return if (length > maxLength) {
        take(maxLength - suffix.length) + suffix
    } else {
        this
    }
}
