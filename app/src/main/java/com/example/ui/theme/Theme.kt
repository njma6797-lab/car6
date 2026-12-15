package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class CallixExtendedColors(
    val incomingBubble: Color,
    val outgoingBubbleStart: Color,
    val outgoingBubbleEnd: Color,
    val glassSurface: Color,
    val shieldEmerald: Color,
    val onlineDot: Color,
    val mutedText: Color,
    val subtleBorder: Color,
    val isDark: Boolean
)

private val LocalCallixColors = staticCompositionLocalOf {
    CallixExtendedColors(
        incomingBubble = DarkIncomingBubble,
        outgoingBubbleStart = DarkOutgoingBubbleStart,
        outgoingBubbleEnd = DarkOutgoingBubbleEnd,
        glassSurface = DarkGlassTint,
        shieldEmerald = CallixEmeraldBright,
        onlineDot = CallixEmeraldBright,
        mutedText = DarkOnSurfaceMuted,
        subtleBorder = DarkOutline,
        isDark = true
    )
}

object CallixTheme {
    val colors: CallixExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalCallixColors.current
}

private val LightColorScheme = lightColorScheme(
    primary = CallixBluePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBFF),
    onPrimaryContainer = Color(0xFF002E69),
    secondary = CallixCyanSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD4F4FA),
    onSecondaryContainer = Color(0xFF003642),
    tertiary = CallixEmeraldShield,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted,
    outline = LightOutline,
    error = CallixCoralAlert,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = CallixCyanGlow,
    onPrimary = Color(0xFF001E38),
    primaryContainer = Color(0xFF0D335B),
    onPrimaryContainer = Color(0xFFD6E9FF),
    secondary = CallixCyanSecondary,
    onSecondary = Color(0xFF002129),
    secondaryContainer = Color(0xFF0C3847),
    onSecondaryContainer = Color(0xFFCFF4FF),
    tertiary = CallixEmeraldBright,
    onTertiary = Color(0xFF002B1C),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted,
    outline = DarkOutline,
    error = CallixCoralAlert,
    onError = Color.White
)

private val CallixShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun CallixTheme(
    themeMode: String = "DARK",
    isArabic: Boolean = true,
    fontScaleMultiplier: Float = 1f,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themeMode.uppercase()) {
        "LIGHT" -> false
        "DARK" -> true
        else -> systemDark
    }
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) {
        CallixExtendedColors(
            incomingBubble = DarkIncomingBubble,
            outgoingBubbleStart = DarkOutgoingBubbleStart,
            outgoingBubbleEnd = DarkOutgoingBubbleEnd,
            glassSurface = DarkGlassTint,
            shieldEmerald = CallixEmeraldBright,
            onlineDot = CallixEmeraldBright,
            mutedText = DarkOnSurfaceMuted,
            subtleBorder = DarkOutline,
            isDark = true
        )
    } else {
        CallixExtendedColors(
            incomingBubble = LightIncomingBubble,
            outgoingBubbleStart = LightOutgoingBubbleStart,
            outgoingBubbleEnd = LightOutgoingBubbleEnd,
            glassSurface = LightGlassTint,
            shieldEmerald = CallixEmeraldShield,
            onlineDot = CallixEmeraldShield,
            mutedText = LightOnSurfaceMuted,
            subtleBorder = LightOutline,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalCallixColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = callixTypography(isArabic = isArabic, fontScaleMultiplier = fontScaleMultiplier),
            shapes = CallixShapes,
            content = content
        )
    }
}
