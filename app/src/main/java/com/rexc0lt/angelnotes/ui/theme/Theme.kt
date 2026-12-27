package com.rexc0lt.angelnotes.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AngelNotesColorScheme = darkColorScheme(
    primary = EvaGreen,
    onPrimary = EvaBlack,
    primaryContainer = EvaPanelRaised,
    onPrimaryContainer = EvaGreen,
    secondary = EvaOrange,
    onSecondary = EvaBlack,
    secondaryContainer = EvaPanelRaised,
    onSecondaryContainer = EvaOrange,
    tertiary = EvaPurple,
    onTertiary = EvaBlack,
    error = EvaRed,
    onError = EvaBlack,
    background = EvaBlack,
    onBackground = EvaText,
    surface = EvaPanel,
    onSurface = EvaText,
    surfaceVariant = EvaPanelRaised,
    onSurfaceVariant = EvaMuted,
    outline = EvaLine,
    outlineVariant = EvaLine,
)

@Composable
fun AngelNotesTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AngelNotesColorScheme,
        typography = AngelNotesTypography,
        content = content,
    )
}
