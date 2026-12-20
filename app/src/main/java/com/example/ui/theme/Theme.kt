package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = SageGreen,
    secondary = SunsetAmber,
    tertiary = LightMossGreen,
    background = PureObsidian,
    surface = CharcoalSlate,
    onPrimary = PureObsidian,
    onSecondary = PureObsidian,
    onBackground = SoftCream,
    onSurface = SoftCream,
    outline = LeafSecondary,
    surfaceVariant = DarkGreySurface,
    onSurfaceVariant = SoftCream
)

private val LightColorScheme = lightColorScheme(
    primary = DeepForestGreen,
    secondary = LeafSecondary,
    tertiary = SunsetAmber,
    background = SoftCream,
    surface = WarmSand,
    onPrimary = SoftCream,
    onSecondary = SoftCream,
    onBackground = CharcoalSlate,
    onSurface = CharcoalSlate,
    outline = DeepForestGreen,
    surfaceVariant = SoftCream,
    onSurfaceVariant = CharcoalSlate
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set to false to preserve our custom premium outdoor brand aesthetic
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
