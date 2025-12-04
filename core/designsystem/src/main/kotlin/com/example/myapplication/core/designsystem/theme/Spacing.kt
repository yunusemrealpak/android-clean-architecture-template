package com.example.myapplication.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Design System Spacing Tokens
 *
 * Consistent spacing scale for the entire application.
 */
@Immutable
data class AppSpacing(
    val none: Dp = 0.dp,
    val extraSmall: Dp = 4.dp,
    val small: Dp = 8.dp,
    val medium: Dp = 16.dp,
    val large: Dp = 24.dp,
    val extraLarge: Dp = 32.dp,
    val huge: Dp = 48.dp,
    val massive: Dp = 64.dp,
)

val LocalSpacing = staticCompositionLocalOf { AppSpacing() }

/**
 * Design System Dimension Tokens
 *
 * Common dimensions used throughout the app.
 */
@Immutable
data class AppDimensions(
    val iconSizeSmall: Dp = 16.dp,
    val iconSizeMedium: Dp = 24.dp,
    val iconSizeLarge: Dp = 32.dp,
    val iconSizeExtraLarge: Dp = 48.dp,

    val buttonHeightSmall: Dp = 32.dp,
    val buttonHeightMedium: Dp = 40.dp,
    val buttonHeightLarge: Dp = 56.dp,

    val dividerThickness: Dp = 1.dp,
    val borderWidth: Dp = 1.dp,
    val borderWidthThick: Dp = 2.dp,

    val cardElevation: Dp = 2.dp,
    val dialogElevation: Dp = 8.dp,

    val minTouchTarget: Dp = 48.dp,
)

val LocalDimensions = staticCompositionLocalOf { AppDimensions() }
