package com.svgv.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val PermanentDarkColorScheme = darkColorScheme(
    primary = LimeAccent,
    onPrimary = OnLimeAccent,
    primaryContainer = LimeAccentMuted,
    onPrimaryContainer = LimeAccent,
    secondary = ElevatedSurface,
    onSecondary = PrimaryText,
    secondaryContainer = SecondarySurface,
    onSecondaryContainer = PrimaryText,
    tertiary = LimeAccent,
    onTertiary = OnLimeAccent,
    background = MainBackground,
    onBackground = PrimaryText,
    surface = MainSurface,
    onSurface = PrimaryText,
    surfaceVariant = SecondarySurface,
    onSurfaceVariant = SecondaryText,
    surfaceContainerLowest = MainBackground,
    surfaceContainerLow = MainSurface,
    surfaceContainer = SecondarySurface,
    surfaceContainerHigh = ElevatedSurface,
    surfaceContainerHighest = ElevatedSurface,
    outline = DividerColor,
    outlineVariant = SubtleBorder,
    error = ErrorColor,
    onError = MainBackground,
    errorContainer = ErrorContainerColor,
    onErrorContainer = ErrorColor,
    scrim = ScrimOverlay
)

/**
 * Permanent dark mode theme.
 * Deliberately ignores Android system theme and disables dynamic colors.
 */
@Composable
fun SvgViewerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PermanentDarkColorScheme,
        typography = SvgViewerTypography,
        shapes = SvgViewerShapes,
        content = content
    )
}
