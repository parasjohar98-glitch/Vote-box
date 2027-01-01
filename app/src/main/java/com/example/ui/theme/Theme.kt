package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class VoteBoxExtraColors(
    val consoleHeaderBg: Color,
    val consoleHeaderText: Color,
    val consoleHeaderSubtext: Color,
    val voteButtonFace: Color,
    val voteButtonRim: Color,
    val ledOff: Color,
    val ledActive: Color,
    val ledGlow: Color,
    val recordedBgTop: Color,
    val recordedBgBottom: Color,
    val amberAccent: Color,
    val amberContainer: Color,
    val onAmberContainer: Color,
    val isDark: Boolean,
)

private val LightExtraColors = VoteBoxExtraColors(
    consoleHeaderBg = ConsoleHeaderBgLight,
    consoleHeaderText = ConsoleHeaderText,
    consoleHeaderSubtext = ConsoleHeaderSubtext,
    voteButtonFace = EvmButtonBlueLight,
    voteButtonRim = EvmButtonBlueRimLight,
    ledOff = EvmLedOffLight,
    ledActive = EvmLedActive,
    ledGlow = EvmLedGlow,
    recordedBgTop = VoteRecordedEmerald,
    recordedBgBottom = VoteRecordedEmeraldDeep,
    amberAccent = AmberWarning,
    amberContainer = AmberContainerLight,
    onAmberContainer = AmberOnContainerLight,
    isDark = false,
)

private val DarkExtraColors = VoteBoxExtraColors(
    consoleHeaderBg = ConsoleHeaderBgDark,
    consoleHeaderText = ConsoleHeaderText,
    consoleHeaderSubtext = ConsoleHeaderSubtext,
    voteButtonFace = EvmButtonBlueDark,
    voteButtonRim = EvmButtonBlueRimDark,
    ledOff = EvmLedOffDark,
    ledActive = EvmLedActive,
    ledGlow = EvmLedGlow,
    recordedBgTop = VoteRecordedEmerald,
    recordedBgBottom = VoteRecordedEmeraldDeep,
    amberAccent = AmberWarning,
    amberContainer = AmberContainerDark,
    onAmberContainer = AmberOnContainerDark,
    isDark = true,
)

val LocalVoteBoxColors = staticCompositionLocalOf { LightExtraColors }

private val LightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = CobaltOnPrimary,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = CobaltOnContainer,
    secondary = EmeraldSecondary,
    onSecondary = EmeraldOnSecondary,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = EmeraldOnContainer,
    tertiary = NavyTertiary,
    onTertiary = NavyOnTertiary,
    background = BallotBackgroundLight,
    onBackground = BallotOnSurfaceLight,
    surface = BallotSurfaceLight,
    onSurface = BallotOnSurfaceLight,
    surfaceVariant = BallotSurfaceHighLight,
    onSurfaceVariant = BallotOnSurfaceVariantLight,
    surfaceContainerLowest = BallotSurfaceLight,
    surfaceContainerLow = BallotSurfaceLowLight,
    surfaceContainer = BallotSurfaceLight,
    surfaceContainerHigh = BallotSurfaceHighLight,
    surfaceContainerHighest = BallotOutlineLight,
    outline = BallotOutlineLight,
    outlineVariant = BallotOutlineVariantLight,
    error = AlertErrorLight,
    onError = Color.White,
    errorContainer = AlertErrorContainerLight,
    onErrorContainer = AlertOnErrorContainerLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = CobaltPrimaryDark,
    onPrimary = CobaltOnPrimaryDark,
    primaryContainer = CobaltContainerDark,
    onPrimaryContainer = CobaltOnContainerDark,
    secondary = EmeraldSecondaryDark,
    onSecondary = EmeraldOnSecondaryDark,
    secondaryContainer = EmeraldContainerDark,
    onSecondaryContainer = EmeraldOnContainerDark,
    tertiary = NavyTertiaryDark,
    onTertiary = NavyOnTertiaryDark,
    background = ConsoleBackgroundDark,
    onBackground = ConsoleOnSurfaceDark,
    surface = ConsoleSurfaceDark,
    onSurface = ConsoleOnSurfaceDark,
    surfaceVariant = ConsoleSurfaceHighDark,
    onSurfaceVariant = ConsoleOnSurfaceVariantDark,
    surfaceContainerLowest = ConsoleBackgroundDark,
    surfaceContainerLow = ConsoleSurfaceLowDark,
    surfaceContainer = ConsoleSurfaceContainerDark,
    surfaceContainerHigh = ConsoleSurfaceHighDark,
    surfaceContainerHighest = ConsoleOutlineDark,
    outline = ConsoleOutlineDark,
    outlineVariant = ConsoleOutlineVariantDark,
    error = AlertErrorDark,
    onError = Color(0xFF450A0A),
    errorContainer = AlertErrorContainerDark,
    onErrorContainer = AlertOnErrorContainerDark,
)

val VoteBoxShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun VoteBoxTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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
