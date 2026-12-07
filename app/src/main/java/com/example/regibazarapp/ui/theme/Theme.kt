package com.example.regibazarapp.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val RegiBazarDarkScheme = darkColorScheme(
    primary = Mauve,
    onPrimary = BrandInk,
    primaryContainer = DarkSurfaceVariant,
    onPrimaryContainer = Mauve,
    secondary = FrostedMint,
    onSecondary = BrandInk,
    secondaryContainer = Color(0xFF284336),
    onSecondaryContainer = FrostedMint,
    tertiary = IcyBlue,
    onTertiary = BrandInk,
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    error = Color(0xFFFFA2B1),
    onError = BrandInk,
    outline = GlassBorder,
    outlineVariant = GlassWhite
)

private val RegiBazarLightScheme = lightColorScheme(
    primary = BrandAccent,
    onPrimary = Color(0xFFFFFDF8),
    primaryContainer = Mauve,
    onPrimaryContainer = BrandAccentPressed,
    secondary = FrostedMint,
    onSecondary = BrandInk,
    secondaryContainer = ActionPrimarySoft,
    onSecondaryContainer = BrandInk,
    tertiary = IcyBlue,
    onTertiary = BrandInk,
    background = LightBackground,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    error = StatusFailedLight,
    onError = Color(0xFFFFFDF8),
    outline = GlassLightBorder,
    outlineVariant = GlassLightOverlay
)

@Composable
fun RegiBazarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) RegiBazarDarkScheme else RegiBazarLightScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = RegiBazarTypography,
        content = content
    )
}