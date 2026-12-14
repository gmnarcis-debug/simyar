package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * توکن‌های فاصله ۴dp بر اساس سیستم گرید استاندارد
 */
data class SimYarSpacingTokens(
    val xxs: Dp = 4.dp,
    val xs: Dp = 8.dp,
    val sm: Dp = 12.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 20.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    val xxxl: Dp = 48.dp
)

val LocalSimYarSpacing = staticCompositionLocalOf { SimYarSpacingTokens() }

/**
 * گوشه‌های استاندارد مدرن (Border Radius Tokens)
 */
val SimYarShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(99.dp)
)

private val SimYarDarkColorScheme = darkColorScheme(
    primary = SimYarCyanPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF172554),
    onPrimaryContainer = Color(0xFFDBEAFE),

    secondary = SimYarSemanticRunning,
    onSecondary = Color(0xFF052E16),
    secondaryContainer = Color(0xFF064E3B),
    onSecondaryContainer = Color(0xFFD1FAE5),

    tertiary = SimYarSemanticWarning,
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = Color(0xFF451A03),
    onTertiaryContainer = Color(0xFFFEF3C7),

    background = SimYarBgDark,
    onBackground = SimYarTextPrimaryDark,

    surface = SimYarSurfaceDark,
    onSurface = SimYarTextPrimaryDark,
    surfaceVariant = SimYarSurfaceElevatedDark,
    onSurfaceVariant = SimYarTextSecondaryDark,

    outline = SimYarBorderDark,
    outlineVariant = SimYarBorderSubtleDark,

    error = SimYarSemanticError,
    onError = Color.White,
    errorContainer = Color(0xFF450A0A),
    onErrorContainer = Color(0xFFFEE2E2)
)

private val SimYarLightColorScheme = lightColorScheme(
    primary = SimYarBluePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),

    secondary = Color(0xFF059669),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF065F46),

    tertiary = Color(0xFFD97706),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF78350F),

    background = SimYarBgLight,
    onBackground = SimYarTextPrimaryLight,

    surface = SimYarSurfaceLight,
    onSurface = SimYarTextPrimaryLight,
    surfaceVariant = SimYarSurfaceElevatedLight,
    onSurfaceVariant = SimYarTextSecondaryLight,

    outline = SimYarBorderLight,
    outlineVariant = SimYarBorderSubtleLight,

    error = SimYarSemanticError,
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B)
)

@Composable
fun SimYarTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SimYarDarkColorScheme else SimYarLightColorScheme

    CompositionLocalProvider(
        LocalSimYarSpacing provides SimYarSpacingTokens()
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = SimYarShapes,
            content = content
        )
    }
}

/**
 * سازگاری با نام قبلی قالب
 */
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    SimYarTheme(darkTheme = darkTheme, content = content)
}
