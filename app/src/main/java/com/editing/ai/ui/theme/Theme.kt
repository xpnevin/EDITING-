package com.editing.ai.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary = md_theme_primaryDark,
    onPrimary = md_theme_onPrimaryDark,
    primaryContainer = md_theme_primaryContainerDark,
    onPrimaryContainer = md_theme_onPrimaryContainerDark,
    secondary = md_theme_secondaryDark,
    onSecondary = md_theme_onSecondaryDark,
    secondaryContainer = md_theme_secondaryContainerDark,
    onSecondaryContainer = md_theme_onSecondaryContainerDark,
    tertiary = md_theme_tertiaryDark,
    onTertiary = md_theme_onTertiaryDark,
    tertiaryContainer = md_theme_tertiaryContainerDark,
    onTertiaryContainer = md_theme_onTertiaryContainerDark,
    error = md_theme_errorDark,
    onError = md_theme_onErrorDark,
    errorContainer = md_theme_errorContainerDark,
    onErrorContainer = md_theme_onErrorContainerDark,
    background = md_theme_backgroundDark,
    onBackground = md_theme_onBackgroundDark,
    surface = md_theme_surfaceDark,
    onSurface = md_theme_onSurfaceDark,
    surfaceVariant = md_theme_surfaceVariantDark,
    onSurfaceVariant = md_theme_onSurfaceVariantDark,
    outline = md_theme_outlineDark,
    outlineVariant = md_theme_outlineVariantDark
)

private val LightColors = lightColorScheme(
    primary = md_theme_primary,
    onPrimary = md_theme_onPrimary,
    primaryContainer = md_theme_primaryContainer,
    onPrimaryContainer = md_theme_onPrimaryContainer,
    secondary = md_theme_secondary,
    onSecondary = md_theme_onSecondary,
    secondaryContainer = md_theme_secondaryContainer,
    onSecondaryContainer = md_theme_onSecondaryContainer,
    tertiary = md_theme_tertiary,
    onTertiary = md_theme_onTertiary,
    tertiaryContainer = md_theme_tertiaryContainer,
    onTertiaryContainer = md_theme_onTertiaryContainer,
    error = md_theme_error,
    onError = md_theme_onError,
    errorContainer = md_theme_errorContainer,
    onErrorContainer = md_theme_onErrorContainer,
    background = md_theme_background,
    onBackground = md_theme_onBackground,
    surface = md_theme_surface,
    onSurface = md_theme_onSurface,
    surfaceVariant = md_theme_surfaceVariant,
    onSurfaceVariant = md_theme_onSurfaceVariant,
    outline = md_theme_outline,
    outlineVariant = md_theme_outlineVariant
)

@Composable
fun EditingAiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
