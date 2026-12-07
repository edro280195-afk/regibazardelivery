package com.example.regibazarapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

/**
 * Tokens visuales aprobados para el rediseño de Regi Bazar.
 */
object RegiBazar2026Tokens {
    val ScreenPadding = 16.dp
    val HeaderHorizontalPadding = 20.dp
    val TouchTarget = 48.dp
    val CardRadius = 24.dp
    val ControlRadius = 20.dp
    val TagRadius = 14.dp
    val RestingElevation = 4.dp
    val RaisedControlElevation = 6.dp
    val PressedControlOffset = 4.dp
}

@Immutable
data class RegiBazar2026Palette(
    val background: Color,
    val surface: Color,
    val surfaceMuted: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val divider: Color,
    val accent: Color,
    val accentPressed: Color,
    val accentSoft: Color,
    val money: Color,
    val moneySoft: Color,
    val info: Color,
    val infoSoft: Color,
    val success: Color,
    val successSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val error: Color,
    val errorSoft: Color,
    val shadow: Color
)

private val Light2026Palette = RegiBazar2026Palette(
    background = LemonChiffon,
    surface = LightSurface,
    surfaceMuted = Color(0xFFF1E5F7),
    textPrimary = BrandInk,
    textSecondary = BrandInkSecondary,
    divider = Color(0xFFE7D8EC),
    accent = BrandAccent,
    accentPressed = BrandAccentPressed,
    accentSoft = Mauve,
    money = Color(0xFF876B31),
    moneySoft = LemonChiffon,
    info = Color(0xFF4D7892),
    infoSoft = IcyBlue,
    success = Color(0xFF4E785E),
    successSoft = FrostedMint,
    warning = Color(0xFF76528A),
    warningSoft = Mauve,
    error = Color(0xFFB54C63),
    errorSoft = Color(0xFFFBE9EE),
    shadow = Color(0x223D3345)
)

private val Dark2026Palette = RegiBazar2026Palette(
    background = DarkBackground,
    surface = DarkSurface,
    surfaceMuted = DarkSurfaceVariant,
    textPrimary = Color(0xFFFFFAFE),
    textSecondary = Color(0xFFD8CDDF),
    divider = Color(0xFF574D60),
    accent = Mauve,
    accentPressed = Color(0xFFF0DDF9),
    accentSoft = Color(0xFF51415E),
    money = LemonChiffon,
    moneySoft = Color(0xFF4D4427),
    info = IcyBlue,
    infoSoft = Color(0xFF2F4856),
    success = FrostedMint,
    successSoft = Color(0xFF284336),
    warning = Mauve,
    warningSoft = Color(0xFF4D3D56),
    error = Color(0xFFFFA2B1),
    errorSoft = Color(0xFF4A2D36),
    shadow = Color(0x770F0A16)
)

@Composable
fun regiBazar2026Palette(): RegiBazar2026Palette =
    if (MaterialTheme.colorScheme.background.luminance() > 0.5f) {
        Light2026Palette
    } else {
        Dark2026Palette
    }
