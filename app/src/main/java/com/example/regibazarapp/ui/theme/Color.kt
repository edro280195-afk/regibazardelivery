package com.example.regibazarapp.ui.theme

import androidx.compose.ui.graphics.Color

// Paleta aprobada de Regi Bazar.
val BabyPink = Color(0xFFFF99C8)
val LemonChiffon = Color(0xFFFCF6BD)
val FrostedMint = Color(0xFFD0F4DE)
val IcyBlue = Color(0xFFA9DEF9)
val Mauve = Color(0xFFE4C1F9)

val BrandInk = Color(0xFF3D3345)
val BrandInkSecondary = Color(0xFF695C70)

// Superficies claras y oscuras.
val DarkBackground = Color(0xFF2A2430)
val DarkSurface = Color(0xFF362F3D)
val DarkSurfaceVariant = Color(0xFF494052)
val DarkCard = Color(0xFF403747)

val LightBackground = LemonChiffon
val LightSurface = Color(0xFFFFFDF8)
val LightSurfaceVariant = Color(0xFFF1E5F7)
val LightCard = Color(0xFFFFFDF8)

// Bordes y capas suaves para superficies táctiles.
val GlassWhite = Color(0x66FFFFFF)
val GlassBorder = Color(0x335E4B6C)
val GlassOverlay = Color(0x1FFFFFFF)
val GlassLight = Color(0xF2FFFDF8)
val GlassLightBorder = Color(0x2E5E4B6C)
val GlassLightOverlay = Color(0x14FFFFFF)

// Acentos accesibles derivados de mauve y mint.
val BrandAccent = Color(0xFF80608F)
val BrandAccentPressed = Color(0xFF654875)
val BrandAccentOverlay = Color(0x33E4C1F9)
val BrandAccentSoft = Mauve

val ActionPrimary = Color(0xFF4E785E)
val ActionPrimaryPressed = Color(0xFF3C634A)
val ActionPrimaryOverlay = Color(0x33D0F4DE)
val ActionPrimarySoft = FrostedMint

// Estados operativos basados en la paleta aprobada.
val StatusPending = Color(0xFF876B31)
val StatusInTransit = Color(0xFF4D7892)
val StatusDelivered = Color(0xFF4E785E)
val StatusFailed = Color(0xFFB54C63)

val StatusPendingLight = Color(0xFF876B31)
val StatusInTransitLight = Color(0xFF4D7892)
val StatusDeliveredLight = Color(0xFF4E785E)
val StatusFailedLight = Color(0xFFB54C63)

// Texto con contraste alto sobre fondos pastel.
val TextPrimary = Color(0xFFFFFAFE)
val TextSecondary = Color(0xFFD8CDDF)
val TextMuted = Color(0xFFB5A8BE)

val TextPrimaryLight = BrandInk
val TextSecondaryLight = BrandInkSecondary
val TextMutedLight = Color(0xFF817487)

// Tinta sobre botones pastel.
val InkOnAccent = BrandInk
val InkOnAction = Color(0xFFFFFDF8)
val InkOnWarning = BrandInk

// Gradientes de marca.
val GradientAccentStart = Mauve
val GradientAccentEnd = BabyPink
val GradientDarkStart = DarkSurfaceVariant
val GradientDarkEnd = DarkBackground

// Colores de métodos de pago.
val CashColor = ActionPrimary
val TransferColor = StatusInTransit
val DepositColor = StatusPending