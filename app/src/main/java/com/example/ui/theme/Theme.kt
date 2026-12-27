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
data class SemanticColors(
    val safe: Color,
    val safeContainer: Color,
    val onSafeContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val onDangerContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val onInfoContainer: Color,
    val violet: Color,
    val violetContainer: Color,
    val onVioletContainer: Color,
    val cardBorder: Color,
    val isDark: Boolean,
)

private val LightSemanticColors = SemanticColors(
    safe = EmeraldLight,
    safeContainer = EmeraldContainerLight,
    onSafeContainer = OnEmeraldContainerLight,
    warning = AmberLight,
    warningContainer = AmberContainerLight,
    onWarningContainer = OnAmberContainerLight,
    danger = CrimsonLight,
    dangerContainer = CrimsonContainerLight,
    onDangerContainer = OnCrimsonContainerLight,
    info = CobaltPrimaryLight,
    infoContainer = CobaltContainerLight,
    onInfoContainer = OnCobaltContainerLight,
    violet = VioletAccentLight,
    violetContainer = VioletContainerLight,
    onVioletContainer = OnVioletContainerLight,
    cardBorder = SlateOutlineLight,
    isDark = false,
)

private val DarkSemanticColors = SemanticColors(
    safe = EmeraldDark,
    safeContainer = EmeraldContainerDark,
    onSafeContainer = OnEmeraldContainerDark,
    warning = AmberDark,
    warningContainer = AmberContainerDark,
    onWarningContainer = OnAmberContainerDark,
    danger = CrimsonDark,
    dangerContainer = CrimsonContainerDark,
    onDangerContainer = OnCrimsonContainerDark,
    info = CobaltPrimaryDark,
    infoContainer = CobaltContainerDark,
    onInfoContainer = OnCobaltContainerDark,
    violet = VioletAccentDark,
    violetContainer = VioletContainerDark,
    onVioletContainer = OnVioletContainerDark,
    cardBorder = ObsidianOutlineDark,
    isDark = true,
)

val LocalSemanticColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
    primary = CobaltPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = CobaltContainerLight,
    onPrimaryContainer = OnCobaltContainerLight,
    secondary = EmeraldLight,
    onSecondary = Color.White,
    secondaryContainer = EmeraldContainerLight,
    onSecondaryContainer = OnEmeraldContainerLight,
    tertiary = VioletAccentLight,
    onTertiary = Color.White,
    tertiaryContainer = VioletContainerLight,
    onTertiaryContainer = OnVioletContainerLight,
    error = CrimsonLight,
    onError = Color.White,
    errorContainer = CrimsonContainerLight,
    onErrorContainer = OnCrimsonContainerLight,
    background = SlateBgLight,
    onBackground = SlateInkLight,
    surface = SlateSurfaceLight,
    onSurface = SlateInkLight,
    surfaceVariant = SlateSurfaceVariantLight,
    onSurfaceVariant = SlateMutedLight,
    outline = SlateOutlineLight,
    outlineVariant = SlateOutlineVariantLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = CobaltPrimaryDark,
    onPrimary = ObsidianBgDark,
    primaryContainer = CobaltContainerDark,
    onPrimaryContainer = OnCobaltContainerDark,
    secondary = EmeraldDark,
    onSecondary = ObsidianBgDark,
    secondaryContainer = EmeraldContainerDark,
    onSecondaryContainer = OnEmeraldContainerDark,
    tertiary = VioletAccentDark,
    onTertiary = ObsidianBgDark,
    tertiaryContainer = VioletContainerDark,
    onTertiaryContainer = OnVioletContainerDark,
    error = CrimsonDark,
    onError = ObsidianBgDark,
    errorContainer = CrimsonContainerDark,
    onErrorContainer = OnCrimsonContainerDark,
    background = ObsidianBgDark,
    onBackground = ObsidianInkDark,
    surface = ObsidianSurfaceDark,
    onSurface = ObsidianInkDark,
    surfaceVariant = ObsidianSurfaceVariantDark,
    onSurfaceVariant = ObsidianMutedDark,
    outline = ObsidianOutlineDark,
    outlineVariant = ObsidianOutlineVariantDark,
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun WulelePhoneTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalSemanticColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}

object WuleleTheme {
    val semantic: SemanticColors
        @Composable get() = LocalSemanticColors.current
}
