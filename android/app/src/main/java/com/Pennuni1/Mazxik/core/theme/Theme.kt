package com.Pennuni1.Mazxik.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val CoralRouteColorScheme = lightColorScheme(
    primary = CoralPrimary,
    onPrimary = TextInverse,
    primaryContainer = CoralSoft,
    onPrimaryContainer = NavyDeep,
    secondary = NavyAccent,
    onSecondary = TextInverse,
    secondaryContainer = SurfaceCool,
    onSecondaryContainer = NavyDeep,
    tertiary = MintTertiary,
    onTertiary = NavyDeep,
    tertiaryContainer = MintSoft,
    onTertiaryContainer = NavyDeep,
    background = BackgroundBase,
    onBackground = TextPrimary,
    surface = SurfacePearl,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCool,
    onSurfaceVariant = TextSecondary,
    outline = LineBorder,
    outlineVariant = LineBorder,
    error = CoralDark,
    onError = TextInverse
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CoralRouteColorScheme,
        typography = AppTypography,
        content = content
    )
}
