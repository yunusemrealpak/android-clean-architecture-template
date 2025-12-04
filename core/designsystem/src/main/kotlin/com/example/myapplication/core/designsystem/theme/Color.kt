package com.example.myapplication.core.designsystem.theme

import androidx.compose.ui.graphics.Color

/**
 * Design System Color Tokens
 *
 * These colors are defined based on the design system provided by the design team.
 * All colors follow Material 3 color scheme guidelines.
 */
object AppColors {
    // Primary Colors
    val Primary10 = Color(0xFF001F24)
    val Primary20 = Color(0xFF00363D)
    val Primary30 = Color(0xFF004F58)
    val Primary40 = Color(0xFF006874)
    val Primary50 = Color(0xFF008391)
    val Primary60 = Color(0xFF00A0B0)
    val Primary70 = Color(0xFF2EBDD0)
    val Primary80 = Color(0xFF53D9EC)
    val Primary90 = Color(0xFFA2EEFF)
    val Primary95 = Color(0xFFD1F7FF)
    val Primary99 = Color(0xFFF5FEFF)

    // Secondary Colors
    val Secondary10 = Color(0xFF051F20)
    val Secondary20 = Color(0xFF1C3436)
    val Secondary30 = Color(0xFF334B4D)
    val Secondary40 = Color(0xFF4A6365)
    val Secondary50 = Color(0xFF637C7E)
    val Secondary60 = Color(0xFF7C9698)
    val Secondary70 = Color(0xFF96B1B2)
    val Secondary80 = Color(0xFFB1CCCE)
    val Secondary90 = Color(0xFFCDE8EA)
    val Secondary95 = Color(0xFFDBF6F8)
    val Secondary99 = Color(0xFFF5FEFF)

    // Tertiary Colors
    val Tertiary10 = Color(0xFF1F1635)
    val Tertiary20 = Color(0xFF342B4B)
    val Tertiary30 = Color(0xFF4B4263)
    val Tertiary40 = Color(0xFF63597B)
    val Tertiary50 = Color(0xFF7C7195)
    val Tertiary60 = Color(0xFF968BAF)
    val Tertiary70 = Color(0xFFB1A5CB)
    val Tertiary80 = Color(0xFFCCC0E7)
    val Tertiary90 = Color(0xFFE8DDFF)
    val Tertiary95 = Color(0xFFF6EEFF)
    val Tertiary99 = Color(0xFFFFFBFF)

    // Error Colors
    val Error10 = Color(0xFF410002)
    val Error20 = Color(0xFF690005)
    val Error30 = Color(0xFF93000A)
    val Error40 = Color(0xFFBA1A1A)
    val Error50 = Color(0xFFDE3730)
    val Error60 = Color(0xFFFF5449)
    val Error70 = Color(0xFFFF897D)
    val Error80 = Color(0xFFFFB4AB)
    val Error90 = Color(0xFFFFDAD6)
    val Error95 = Color(0xFFFFEDEA)
    val Error99 = Color(0xFFFFFBFF)

    // Neutral Colors
    val Neutral10 = Color(0xFF191C1D)
    val Neutral20 = Color(0xFF2D3132)
    val Neutral30 = Color(0xFF444748)
    val Neutral40 = Color(0xFF5C5F60)
    val Neutral50 = Color(0xFF747778)
    val Neutral60 = Color(0xFF8E9192)
    val Neutral70 = Color(0xFFA9ACAD)
    val Neutral80 = Color(0xFFC4C7C8)
    val Neutral90 = Color(0xFFE1E3E3)
    val Neutral95 = Color(0xFFEFF1F1)
    val Neutral99 = Color(0xFFFAFDFD)

    // Neutral Variant Colors
    val NeutralVariant10 = Color(0xFF141D1E)
    val NeutralVariant20 = Color(0xFF293233)
    val NeutralVariant30 = Color(0xFF3F4949)
    val NeutralVariant40 = Color(0xFF576061)
    val NeutralVariant50 = Color(0xFF70797A)
    val NeutralVariant60 = Color(0xFF899393)
    val NeutralVariant70 = Color(0xFFA4ADAE)
    val NeutralVariant80 = Color(0xFFBFC8C9)
    val NeutralVariant90 = Color(0xFFDBE5E5)
    val NeutralVariant95 = Color(0xFFE9F3F3)
    val NeutralVariant99 = Color(0xFFF5FEFF)

    // Surface Colors
    val White = Color(0xFFFFFFFF)
    val Black = Color(0xFF000000)

    // Semantic Colors
    val Success = Color(0xFF2E7D32)
    val Warning = Color(0xFFF9A825)
    val Info = Color(0xFF1976D2)
}

// Light Theme Colors
internal val LightPrimary = AppColors.Primary40
internal val LightOnPrimary = AppColors.White
internal val LightPrimaryContainer = AppColors.Primary90
internal val LightOnPrimaryContainer = AppColors.Primary10

internal val LightSecondary = AppColors.Secondary40
internal val LightOnSecondary = AppColors.White
internal val LightSecondaryContainer = AppColors.Secondary90
internal val LightOnSecondaryContainer = AppColors.Secondary10

internal val LightTertiary = AppColors.Tertiary40
internal val LightOnTertiary = AppColors.White
internal val LightTertiaryContainer = AppColors.Tertiary90
internal val LightOnTertiaryContainer = AppColors.Tertiary10

internal val LightError = AppColors.Error40
internal val LightOnError = AppColors.White
internal val LightErrorContainer = AppColors.Error90
internal val LightOnErrorContainer = AppColors.Error10

internal val LightBackground = AppColors.Neutral99
internal val LightOnBackground = AppColors.Neutral10
internal val LightSurface = AppColors.Neutral99
internal val LightOnSurface = AppColors.Neutral10
internal val LightSurfaceVariant = AppColors.NeutralVariant90
internal val LightOnSurfaceVariant = AppColors.NeutralVariant30
internal val LightOutline = AppColors.NeutralVariant50
internal val LightOutlineVariant = AppColors.NeutralVariant80

internal val LightInverseSurface = AppColors.Neutral20
internal val LightInverseOnSurface = AppColors.Neutral95
internal val LightInversePrimary = AppColors.Primary80

// Dark Theme Colors
internal val DarkPrimary = AppColors.Primary80
internal val DarkOnPrimary = AppColors.Primary20
internal val DarkPrimaryContainer = AppColors.Primary30
internal val DarkOnPrimaryContainer = AppColors.Primary90

internal val DarkSecondary = AppColors.Secondary80
internal val DarkOnSecondary = AppColors.Secondary20
internal val DarkSecondaryContainer = AppColors.Secondary30
internal val DarkOnSecondaryContainer = AppColors.Secondary90

internal val DarkTertiary = AppColors.Tertiary80
internal val DarkOnTertiary = AppColors.Tertiary20
internal val DarkTertiaryContainer = AppColors.Tertiary30
internal val DarkOnTertiaryContainer = AppColors.Tertiary90

internal val DarkError = AppColors.Error80
internal val DarkOnError = AppColors.Error20
internal val DarkErrorContainer = AppColors.Error30
internal val DarkOnErrorContainer = AppColors.Error90

internal val DarkBackground = AppColors.Neutral10
internal val DarkOnBackground = AppColors.Neutral90
internal val DarkSurface = AppColors.Neutral10
internal val DarkOnSurface = AppColors.Neutral90
internal val DarkSurfaceVariant = AppColors.NeutralVariant30
internal val DarkOnSurfaceVariant = AppColors.NeutralVariant80
internal val DarkOutline = AppColors.NeutralVariant60
internal val DarkOutlineVariant = AppColors.NeutralVariant30

internal val DarkInverseSurface = AppColors.Neutral90
internal val DarkInverseOnSurface = AppColors.Neutral20
internal val DarkInversePrimary = AppColors.Primary40
