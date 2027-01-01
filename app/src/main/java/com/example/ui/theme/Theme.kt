package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class VoteBoxExtraColors(
    val bgTop: Color,
    val bgBottom: Color,
    val headerSurface: Color,
    val cardBorder: Color,
    val brandGradientStart: Color,
    val brandGradientEnd: Color,
    val voteGradientStart: Color,
    val voteGradientEnd: Color,
    val voteButtonShadow: Color,
    val ledGlow: Color,
    val recordedGradientStart: Color,
    val recordedGradientMid: Color,
    val recordedGradientEnd: Color,
    val winnerGoldStart: Color,
    val winnerGoldEnd: Color,
    val amberAccent: Color,
    val amberContainer: Color,
    val onAmberContainer: Color,
    val softShadowTint: Color,
    val isDark: Boolean,
) {
    val backgroundBrush: Brush
        get() = Brush.verticalGradient(colors = listOf(bgTop, bgBottom))

    val brandBrush: Brush
        get() = Brush.horizontalGradient(colors = listOf(brandGradientStart, brandGradientEnd))

    val voteBrush: Brush
        get() = Brush.horizontalGradient(colors = listOf(voteGradientStart, voteGradientEnd))

    val recordedBrush: Brush
        get() = Brush.linearGradient(
            colors = listOf(recordedGradientStart, recordedGradientMid, recordedGradientEnd),
        )

    val winnerGoldBrush: Brush
        get() = Brush.linearGradient(colors = listOf(winnerGoldStart, winnerGoldEnd))
}

private val LightExtraColors = VoteBoxExtraColors(
    bgTop = AuroraBgTop,
    bgBottom = AuroraBgBottom,
    headerSurface = Color(0xF5FFFFFF),
    cardBorder = AuroraBorder,
    brandGradientStart = AuroraIndigo,
    brandGradientEnd = AuroraElectricBlue,
    voteGradientStart = AuroraEmerald,
    voteGradientEnd = AuroraEmeraldDeep,
    voteButtonShadow = Color(0x4510B981),
    ledGlow = AuroraMintGlow,
    recordedGradientStart = AuroraEmerald,
    recordedGradientMid = AuroraTeal,
    recordedGradientEnd = AuroraTealDeep,
    winnerGoldStart = Color(0xFFF59E0B),
    winnerGoldEnd = Color(0xFFF97316),
    amberAccent = AuroraAmberDeep,
    amberContainer = AuroraAmberContainer,
    onAmberContainer = AuroraOnAmberContainer,
    softShadowTint = Color(0x184F46E5),
    isDark = false,
)

private val DarkExtraColors = VoteBoxExtraColors(
    bgTop = TwilightBgTop,
    bgBottom = TwilightBgBottom,
    headerSurface = Color(0xF21E293B),
    cardBorder = TwilightBorder,
    brandGradientStart = AuroraIndigo,
    brandGradientEnd = AuroraElectricBlue,
    voteGradientStart = AuroraEmerald,
    voteGradientEnd = AuroraTeal,
    voteButtonShadow = Color(0x5510B981),
    ledGlow = AuroraMintGlow,
    recordedGradientStart = AuroraEmerald,
    recordedGradientMid = AuroraTeal,
    recordedGradientEnd = AuroraTealDeep,
    winnerGoldStart = Color(0xFFF59E0B),
    winnerGoldEnd = Color(0xFFF97316),
    amberAccent = AuroraAmber,
    amberContainer = TwilightAmberContainer,
    onAmberContainer = TwilightOnAmberContainer,
    softShadowTint = Color(0x33000000),
    isDark = true,
)

val LocalVoteBoxColors = staticCompositionLocalOf { LightExtraColors }

private val LightColorScheme = lightColorScheme(
    primary = AuroraIndigo,
    onPrimary = Color.White,
    primaryContainer = AuroraIndigoContainer,
    onPrimaryContainer = AuroraOnIndigoContainer,
    secondary = AuroraEmeraldDeep,
    onSecondary = Color.White,
    secondaryContainer = AuroraEmeraldContainer,
    onSecondaryContainer = AuroraOnEmeraldContainer,
    tertiary = AuroraViolet,
    onTertiary = Color.White,
    background = AuroraBgTop,
    onBackground = AuroraTextPrimary,
    surface = AuroraSurfaceWhite,
    onSurface = AuroraTextPrimary,
    surfaceVariant = AuroraSurfaceTint,
    onSurfaceVariant = AuroraTextSecondary,
    surfaceContainerLowest = AuroraSurfaceWhite,
    surfaceContainerLow = AuroraSurfaceSoft,
    surfaceContainer = AuroraSurfaceWhite,
    surfaceContainerHigh = AuroraSurfaceTint,
    surfaceContainerHighest = AuroraBorder,
    outline = AuroraBorderStrong,
    outlineVariant = AuroraBorder,
    error = AuroraError,
    onError = Color.White,
    errorContainer = AuroraErrorContainer,
    onErrorContainer = AuroraOnErrorContainer,
)

private val DarkColorScheme = darkColorScheme(
    primary = TwilightPrimary,
    onPrimary = Color(0xFF1E1B4B),
    primaryContainer = Color(0xFF312E81),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = TwilightEmerald,
    onSecondary = Color(0xFF022C22),
    secondaryContainer = Color(0xFF065F46),
    onSecondaryContainer = Color(0xFFD1FAE5),
    tertiary = AuroraViolet,
    onTertiary = Color.White,
    background = TwilightBgTop,
    onBackground = TwilightTextPrimary,
    surface = TwilightSurface,
    onSurface = TwilightTextPrimary,
    surfaceVariant = TwilightSurfaceHigh,
    onSurfaceVariant = TwilightTextSecondary,
    surfaceContainerLowest = TwilightBgBottom,
    surfaceContainerLow = TwilightSurfaceLow,
    surfaceContainer = TwilightSurface,
    surfaceContainerHigh = TwilightSurfaceHigh,
    surfaceContainerHighest = TwilightBorder,
    outline = TwilightBorderStrong,
    outlineVariant = TwilightBorder,
    error = Color(0xFFFB7185),
    onError = Color(0xFF4C0519),
    errorContainer = TwilightErrorContainer,
    onErrorContainer = TwilightOnErrorContainer,
)

val VoteBoxShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun VoteBoxTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors

    CompositionLocalProvider(LocalVoteBoxColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VoteBoxTypography,
            shapes = VoteBoxShapes,
            content = content,
        )
    }
}

object VoteBoxTheme {
    val extra: VoteBoxExtraColors
        @Composable
        get() = LocalVoteBoxColors.current
}
