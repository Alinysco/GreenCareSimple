package com.greencare.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GreenCareLightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = PureWhite,
    primaryContainer = MintGreen,
    onPrimaryContainer = InkPrimary,
    secondary = SageGreen,
    onSecondary = PureWhite,
    secondaryContainer = MintGreen,
    onSecondaryContainer = InkPrimary,
    tertiary = ForestGreen,
    onTertiary = PureWhite,
    tertiaryContainer = MintGreen,
    onTertiaryContainer = InkPrimary,
    background = CreamBackground,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = MintGreen,
    onSurfaceVariant = InkSecondary,
    outline = SageBorder,
    error = AlertRed,
    errorContainer = AlertRedSoft
)

@Composable
fun GreenCareTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GreenCareLightColorScheme,
        typography = GreenCareTypography,
        content = content
    )
}
