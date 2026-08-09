package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

enum class ThemeMode {
    SYSTEM,
    DARK,
    LIGHT
}

private val DarkColorScheme = darkColorScheme(
    primary = SophisticatedPrimary,
    onPrimary = SophisticatedOnPrimary,
    primaryContainer = SophisticatedPrimaryContainer,
    onPrimaryContainer = SophisticatedOnPrimaryContainer,
    inversePrimary = SophisticatedInversePrimary,
    secondary = SophisticatedSecondary,
    onSecondary = SophisticatedOnSecondary,
    secondaryContainer = SophisticatedSecondaryContainer,
    onSecondaryContainer = SophisticatedOnSecondaryContainer,
    tertiary = SophisticatedTertiary,
    onTertiary = SophisticatedOnTertiary,
    tertiaryContainer = SophisticatedTertiaryContainer,
    onTertiaryContainer = SophisticatedOnTertiaryContainer,
    background = SophisticatedBg,
    onBackground = SophisticatedOnBackground,
    surface = SophisticatedSurface,
    onSurface = SophisticatedOnSurface,
    surfaceVariant = SophisticatedSurfaceVariant,
    onSurfaceVariant = SophisticatedOnSurfaceVariant,
    surfaceContainer = SophisticatedSurfaceContainer,
    surfaceContainerHigh = SophisticatedSurfaceContainerHigh,
    surfaceContainerHighest = SophisticatedSurfaceContainerHighest,
    inverseSurface = SophisticatedInverseSurface,
    inverseOnSurface = SophisticatedInverseOnSurface,
    outline = SophisticatedCardBorder,
    outlineVariant = SophisticatedCardBorder
)

private val LightColorScheme = lightColorScheme(
    primary = SophisticatedLightPrimary,
    onPrimary = SophisticatedLightOnPrimary,
    primaryContainer = SophisticatedLightPrimaryContainer,
    onPrimaryContainer = SophisticatedLightOnPrimaryContainer,
    secondary = SophisticatedLightSecondary,
    onSecondary = SophisticatedLightOnSecondary,
    secondaryContainer = SophisticatedLightSecondaryContainer,
    onSecondaryContainer = SophisticatedLightOnSecondaryContainer,
    tertiary = SophisticatedLightTertiary,
    onTertiary = SophisticatedLightOnTertiary,
    tertiaryContainer = SophisticatedLightTertiaryContainer,
    onTertiaryContainer = SophisticatedLightOnTertiaryContainer,
    background = SophisticatedLightBg,
    onBackground = SophisticatedLightOnBackground,
    surface = SophisticatedLightSurface,
    onSurface = SophisticatedLightOnSurface,
    surfaceVariant = SophisticatedLightSurfaceVariant,
    onSurfaceVariant = SophisticatedLightOnSurfaceVariant,
    surfaceContainer = SophisticatedLightSurfaceContainer,
    surfaceContainerHigh = SophisticatedLightSurfaceContainerHigh,
    surfaceContainerHighest = SophisticatedLightSurfaceContainerHighest,
    outline = SophisticatedLightCardBorder,
    outlineVariant = SophisticatedLightCardBorder
)

/**
 * Main ThemeProvider that handles system settings, dark/light theme options, and custom Material 3 definitions.
 */
@Composable
fun ThemeProvider(
    themeMode: ThemeMode = ThemeMode.DARK,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun StudyFlowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val themeMode = if (darkTheme) ThemeMode.DARK else ThemeMode.LIGHT
    ThemeProvider(themeMode = themeMode, dynamicColor = dynamicColor, content = content)
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    StudyFlowTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}

