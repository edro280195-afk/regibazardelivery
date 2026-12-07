package com.example.regibazarapp.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.regibazarapp.ui.theme.BabyPink
import com.example.regibazarapp.ui.theme.FrostedMint
import com.example.regibazarapp.ui.theme.IcyBlue
import com.example.regibazarapp.ui.theme.LemonChiffon
import com.example.regibazarapp.ui.theme.Mauve
import com.example.regibazarapp.ui.theme.Poppins

enum class RegiPastelTone {
    MINT,
    BLUE,
    MAUVE,
    LEMON,
    PINK,
    NEUTRAL
}

@Immutable
data class RegiTactilePalette(
    val isDark: Boolean,
    val background: Color,
    val cardTop: Color,
    val cardBottom: Color,
    val cardBorder: Color,
    val cardLip: Color,
    val cardShadow: Color,
    val wellBg: Color,
    val wellBorder: Color,
    val sheetTop: Color,
    val sheetBottom: Color,
    val ink: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val inkMint: Color,
    val inkBlue: Color,
    val inkPlum: Color,
    val inkAmber: Color,
    val inkRose: Color,
    val divider: Color
)

@Composable
fun rememberRegiTactilePalette(isDark: Boolean): RegiTactilePalette = remember(isDark) {
    if (isDark) {
        RegiTactilePalette(
            isDark = true,
            background = Color(0xFF251F2B),
            cardTop = Color(0xFF362E40),
            cardBottom = Color(0xFF2E2737),
            cardBorder = Color(0x1EFFFFFF),
            cardLip = Color(0x8C120C1A),
            cardShadow = Color(0x52000000),
            wellBg = Color(0xFF282130),
            wellBorder = Color(0x1AFFFFFF),
            sheetTop = Color(0xFF372F42),
            sheetBottom = Color(0xFF2B2434),
            ink = Color(0xFFFFFAFD),
            inkSecondary = Color(0xFFC2B5CF),
            inkMuted = Color(0xFF9384A3),
            inkMint = FrostedMint,
            inkBlue = IcyBlue,
            inkPlum = Mauve,
            inkAmber = LemonChiffon,
            inkRose = BabyPink,
            divider = Color(0x1EFFFFFF)
        )
    } else {
        RegiTactilePalette(
            isDark = false,
            background = Color(0xFFFFFBF8),
            cardTop = Color(0xFCFFFEFC),
            cardBottom = Color(0xFFFCF8FF),
            cardBorder = Color(0xF5FFFFFF),
            cardLip = Color(0x52BEA6D0),
            cardShadow = Color(0x1F7E6098),
            wellBg = Color(0xFFF7F2FB),
            wellBorder = Color(0x33BEA0D4),
            sheetTop = Color(0xFFFFFEFC),
            sheetBottom = Color(0xFFFCF8FF),
            ink = Color(0xFF342A3D),
            inkSecondary = Color(0xFF6C5E78),
            inkMuted = Color(0xFF92849E),
            inkMint = Color(0xFF1D4434),
            inkBlue = Color(0xFF23536D),
            inkPlum = Color(0xFF5B326C),
            inkAmber = Color(0xFF6E5114),
            inkRose = Color(0xFF9D3458),
            divider = Color(0x28A084B8)
        )
    }
}

/**
 * Fondo aurora pastel de pantalla completa para las vistas operativas de Regi Bazar.
 */
@Composable
fun RegiScreenAuroraBackdrop(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(if (isDark) Color(0xFF251F2B) else Color(0xFFFFFBF8))
    ) {
        val w = size.width
        val h = size.height

        fun cloud(cx: Float, cy: Float, radius: Float, color: Color) {
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0f to color,
                        0.50f to color.copy(alpha = color.alpha * 0.42f),
                        1f to Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = radius
                ),
                radius = radius,
                center = Offset(cx, cy)
            )
        }

        cloud(w * 0.06f, h * 0.04f, w * 0.64f, BabyPink.copy(alpha = if (isDark) 0.17f else 0.40f))
        cloud(w * 0.94f, h * 0.06f, w * 0.68f, IcyBlue.copy(alpha = if (isDark) 0.17f else 0.46f))
        cloud(w * 0.50f, h * 0.22f, w * 0.66f, Mauve.copy(alpha = if (isDark) 0.18f else 0.34f))
        cloud(w * 0.12f, h * 0.46f, w * 0.62f, LemonChiffon.copy(alpha = if (isDark) 0.09f else 0.46f))
        cloud(w * 0.88f, h * 0.82f, w * 0.64f, FrostedMint.copy(alpha = if (isDark) 0.11f else 0.42f))
    }
}

/**
 * Botón táctil cuadrado 3D para encabezados (atrás, búsqueda, chat, opciones, optimizar).
 */
@Composable
fun RegiTactileIconButton(
    icon: ImageVector,
    contentDescription: String,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    badgeCount: Int = 0,
    showAlertDot: Boolean = false,
    isActive: Boolean = false,
    iconTint: Color? = null
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val view = LocalView.current
    val pressOffset by animateDpAsState(
        targetValue = if (pressed) 2.5.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "tactile-icon-press"
    )
    val radius = 15.dp
    val shape = RoundedCornerShape(radius)

    val topBrush = when {
        isActive && isDark -> Brush.verticalGradient(listOf(Color(0xFF56426B), Color(0xFF453459)))
        isActive -> Brush.verticalGradient(listOf(Color(0xFFF5E3FF), Mauve))
        isDark -> Brush.verticalGradient(listOf(Color(0xFF3E354A), Color(0xFF322B3C)))
        else -> Brush.verticalGradient(listOf(Color.White, Color(0xFFF9F4FC)))
    }
    val lipColor = when {
        isActive && !isDark -> Color(0x80AE7ED1)
        isDark -> Color(0x96100B16)
        else -> Color(0x57B69ACC)
    }
    val resolvedTint = iconTint ?: when {
        isActive && isDark -> Mauve
        isActive -> Color(0xFF5B326C)
        isDark -> Color(0xFFFFFAFD)
        else -> Color(0xFF342A3D)
    }

    Box(modifier = modifier.size(width = size, height = size + 3.dp)) {
        // Pedestal 3D
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(size)
                .softColoredShadow(
                    color = if (isDark) Color(0x45000000) else Color(0x2082669B),
                    cornerRadius = radius,
                    blurRadius = 12.dp,
                    offsetY = 5.dp
                )
                .clip(shape)
                .background(lipColor)
        )
        // Superficie presionable
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = pressOffset)
                .size(size)
                .clip(shape)
                .background(topBrush)
                .border(
                    width = 1.4.dp,
                    color = if (isDark) Color.White.copy(alpha = 0.13f) else Color.White.copy(alpha = 0.95f),
                    shape = shape
                )
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    role = Role.Button
                ) {
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    onClick()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = resolvedTint,
                modifier = Modifier.size(19.dp)
            )
        }

        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 3.dp, y = (-3).dp)
                    .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF69A8))
                    .border(1.8.dp, if (isDark) Color(0xFF251F2B) else Color.White, CircleShape)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    lineHeight = 11.sp
                )
            }
        } else if (showAlertDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-1).dp, y = 1.dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF69A8))
                    .border(1.5.dp, if (isDark) Color(0xFF251F2B) else Color.White, CircleShape)
            )
        }
    }
}

/**
 * Tarjeta escultórica 3D (porcelana en modo claro / ciruela aterciopelada en oscuro).
 */
@Composable
fun RegiTactileCard(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    lipDepth: Dp = 4.dp,
    accentBorder: Color? = null,
    accentLip: Color? = null,
    backgroundBrush: Brush? = null,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val t = rememberRegiTactilePalette(isDark)
    val shape = RoundedCornerShape(cornerRadius)
    val resolvedBrush = backgroundBrush ?: Brush.verticalGradient(listOf(t.cardTop, t.cardBottom))
    val resolvedBorder = accentBorder ?: t.cardBorder
    val resolvedLip = accentLip ?: t.cardLip

    Box(
        modifier = modifier
            .fillMaxWidth()
            .softColoredShadow(
                color = t.cardShadow,
                cornerRadius = cornerRadius,
                blurRadius = 20.dp,
                offsetY = 9.dp
            )
            .clip(shape)
            .background(resolvedLip)
            .padding(bottom = lipDepth)
            .clip(shape)
            .background(resolvedBrush)
            .border(1.4.dp, resolvedBorder, shape)
            .let { base ->
                if (onClick != null) {
                    base.clickable(onClick = onClick)
                } else {
                    base
                }
            }
            .padding(contentPadding),
        content = content
    )
}

/**
 * Pozo interior tallado Soft Neumorphism (tablas financieras, manifiestos, notas, buscadores).
 */
@Composable
fun RegiCarvedWell(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(11.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val t = rememberRegiTactilePalette(isDark)
    val shape = RoundedCornerShape(cornerRadius)
    val innerShadow = if (isDark) Color(0x52000000) else Color(0x16604678)
    val innerHighlight = if (isDark) Color.White.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.90f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(backgroundColor ?: t.wellBg)
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(innerShadow, Color.Transparent),
                        startY = 0f,
                        endY = 8.dp.toPx()
                    ),
                    size = Size(size.width, 8.dp.toPx())
                )
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, innerHighlight),
                        startY = size.height - 4.dp.toPx(),
                        endY = size.height
                    ),
                    topLeft = Offset(0f, size.height - 4.dp.toPx()),
                    size = Size(size.width, 4.dp.toPx())
                )
            }
            .border(1.1.dp, borderColor ?: t.wellBorder, shape)
            .let { m -> if (onClick != null) m.clickable(onClick = onClick) else m }
            .padding(contentPadding),
        content = content
    )
}

/**
 * Barra de progreso 3D tallada (FrostedMint para entregadas + BabyPink para incidencias).
 */
@Composable
fun RegiTactileProgressBar(
    deliveredFraction: Float,
    failedFraction: Float = 0f,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    height: Dp = 10.5.dp
) {
    val safeDelivered = deliveredFraction.coerceIn(0f, 1f)
    val safeFailed = failedFraction.coerceIn(0f, (1f - safeDelivered).coerceAtLeast(0f))
    val trackColor = if (isDark) Color(0xFF231C2B) else Color(0xFFF0EAF5)
    val shape = CircleShape

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(trackColor)
            .border(0.8.dp, if (isDark) Color.White.copy(alpha = 0.07f) else Color(0x1A604678), shape)
            .padding(1.5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (safeDelivered > 0.005f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(safeDelivered)
                        .clip(shape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF9BE7BF), Color(0xFF5DC794))
                            )
                        )
                )
            }
            if (safeFailed > 0.005f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(safeFailed)
                        .clip(shape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(BabyPink, Color(0xFFEF6EA7))
                            )
                        )
                )
            }
            val remaining = (1f - safeDelivered - safeFailed).coerceAtLeast(0f)
            if (remaining > 0.005f) {
                Spacer(Modifier.weight(remaining))
            }
        }
    }
}

/**
 * Baldosa pastel 3D extruida (Bento pulso operativo & panel de mando).
 */
@Composable
fun RegiPastelTile(
    tone: RegiPastelTone,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    lipDepth: Dp = 3.5.dp,
    contentPadding: PaddingValues = PaddingValues(10.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val view = LocalView.current
    val pressOffset by animateDpAsState(
        targetValue = if (pressed) lipDepth - 0.5.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMedium),
        label = "pastel-tile-press"
    )
    val style = remember(tone, isDark) { pastelToneStyle(tone, isDark) }
    val shape = RoundedCornerShape(cornerRadius)

    Box(modifier = modifier.padding(bottom = lipDepth)) {
        // Pedestal extruido
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = lipDepth)
                .softColoredShadow(
                    color = style.shadow,
                    cornerRadius = cornerRadius,
                    blurRadius = 14.dp,
                    offsetY = 6.dp
                )
                .clip(shape)
                .background(style.lip)
        )
        // Superficie pastel táctil
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = pressOffset)
                .clip(shape)
                .background(Brush.linearGradient(listOf(style.top, style.bottom)))
                .border(1.3.dp, style.border, shape)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    role = Role.Button
                ) {
                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    onClick()
                }
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Botón burbuja 3D compacto (CTA principal de tarjetas, docks inferiores y FAB).
 */
@Composable
fun RegiCompactBubbleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    badgeText: String? = null,
    tone: RegiPastelTone = RegiPastelTone.MINT,
    isDark: Boolean = false,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    height: Dp = 50.dp,
    cornerRadius: Dp = 19.dp
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val view = LocalView.current
    val lipDepth = 4.5.dp
    val pressOffset by animateDpAsState(
        targetValue = if (pressed && enabled && !isLoading) lipDepth - 0.5.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium),
        label = "compact-bubble-press"
    )
    val style = remember(tone, isDark) { pastelToneStyle(tone, isDark) }
    val shape = RoundedCornerShape(cornerRadius)
    val contentAlpha = if (enabled) 1f else 0.52f

    Box(
        modifier = modifier
            .height(height + lipDepth)
            .graphicsLayer { alpha = contentAlpha }
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(height)
                .softColoredShadow(
                    color = style.shadow,
                    cornerRadius = cornerRadius,
                    blurRadius = if (pressed) 8.dp else 18.dp,
                    offsetY = if (pressed) 3.dp else 9.dp
                )
                .clip(shape)
                .background(style.lip)
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = pressOffset)
                .fillMaxWidth()
                .height(height)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(style.top, style.bottom)))
                .border(1.4.dp, style.border, shape)
                .drawWithContent {
                    val insetX = 14.dp.toPx()
                    val sheenH = 16.dp.toPx()
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isDark) 0.18f else 0.58f),
                                Color.Transparent
                            ),
                            startY = 2.5.dp.toPx(),
                            endY = 2.5.dp.toPx() + sheenH
                        ),
                        topLeft = Offset(insetX, 2.5.dp.toPx()),
                        size = Size((size.width - insetX * 2f).coerceAtLeast(0f), sheenH),
                        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                    )
                    drawContent()
                }
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    enabled = enabled && !isLoading,
                    role = Role.Button
                ) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                    } else {
                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    }
                    onClick()
                }
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(17.dp),
                        color = style.ink,
                        strokeWidth = 2.2.dp
                    )
                } else if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = style.ink,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = text,
                    color = style.ink,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!badgeText.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(style.ink.copy(alpha = 0.13f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badgeText,
                            color = style.ink,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * Chip de filtro táctil 3D (con lip extruido al activarse).
 */
@Composable
fun RegiTactileFilterPill(
    label: String,
    selected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: RegiPastelTone = RegiPastelTone.BLUE
) {
    val style = remember(tone, isDark) { pastelToneStyle(tone, isDark) }
    val bgTop by animateColorAsState(
        targetValue = if (selected) style.top else if (isDark) Color(0xFF352D40) else Color(0xF0FFFFFF),
        animationSpec = tween(160),
        label = "pill-top"
    )
    val bgBottom by animateColorAsState(
        targetValue = if (selected) style.bottom else if (isDark) Color(0xFF2E2738) else Color(0xFFF8F4FC),
        animationSpec = tween(160),
        label = "pill-bottom"
    )
    val txtColor by animateColorAsState(
        targetValue = if (selected) style.ink else if (isDark) Color(0xFFC9BDD6) else Color(0xFF6C5E78),
        animationSpec = tween(160),
        label = "pill-ink"
    )
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .height(34.dp)
            .clip(shape)
            .background(if (selected) style.lip else if (isDark) Color(0x66100A18) else Color(0x36B69ECC))
            .padding(bottom = if (selected) 2.5.dp else 1.5.dp)
            .clip(shape)
            .background(Brush.linearGradient(listOf(bgTop, bgBottom)))
            .border(
                width = 1.2.dp,
                color = if (selected) style.border else if (isDark) Color.White.copy(alpha = 0.09f) else Color(0x38BEA0D4),
                shape = shape
            )
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = txtColor,
            fontFamily = Poppins,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = 11.5.sp,
            maxLines = 1
        )
    }
}

/**
 * Buscador tallado Soft Neumorphism reutilizable.
 */
@Composable
fun RegiTactileSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val t = rememberRegiTactilePalette(isDark)
    RegiCarvedWell(
        isDark = isDark,
        cornerRadius = 16.dp,
        backgroundColor = if (isDark) Color(0xFF2D2536) else Color(0xEBFFFFFF),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
        modifier = modifier.height(44.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = t.inkMuted,
                modifier = Modifier.size(18.dp)
            )
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = t.inkMuted,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = t.ink,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    ),
                    cursorBrush = SolidColor(if (isDark) Mauve else Color(0xFFB04F82)),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (value.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(t.inkSecondary.copy(alpha = 0.14f))
                        .clickable { onValueChange("") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Limpiar búsqueda",
                        tint = t.inkSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

/**
 * Punto pulsante suave para rutas «En curso».
 */
@Composable
fun RegiLivePulseDot(
    color: Color = Color(0xFF36C483),
    reducedMotion: Boolean = rememberReducedMotion(),
    size: Dp = 6.dp
) {
    val infinite = rememberInfiniteTransition(label = "live-dot")
    val scale by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live-dot-scale"
    )
    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                val s = if (reducedMotion) 1f else scale
                scaleX = s
                scaleY = s
            }
            .clip(CircleShape)
            .background(color)
    )
}

@Immutable
internal data class PastelToneStyle(
    val top: Color,
    val bottom: Color,
    val lip: Color,
    val border: Color,
    val shadow: Color,
    val ink: Color
)

internal fun pastelToneStyle(tone: RegiPastelTone, isDark: Boolean): PastelToneStyle = when (tone) {
    RegiPastelTone.MINT -> if (isDark) {
        PastelToneStyle(
            top = Color(0xFFD7F8E6),
            bottom = Color(0xFFA2E4C1),
            lip = Color(0xFF569E79),
            border = Color.White.copy(alpha = 0.45f),
            shadow = Color(0x52000000),
            ink = Color(0xFF1A3F2F)
        )
    } else {
        PastelToneStyle(
            top = Color(0xFFDEF9EA),
            bottom = Color(0xFFA6E6C4),
            lip = Color(0xFF6DBB93),
            border = Color(0x8884CCA6),
            shadow = Color(0x4058AC80),
            ink = Color(0xFF1D4434)
        )
    }

    RegiPastelTone.BLUE -> if (isDark) {
        PastelToneStyle(
            top = Color(0xFF3D556A),
            bottom = Color(0xFF2E4458),
            lip = Color(0xFF1C2C3B),
            border = IcyBlue.copy(alpha = 0.36f),
            shadow = Color(0x4A000000),
            ink = Color(0xFFDDF4FF)
        )
    } else {
        PastelToneStyle(
            top = Color(0xFFE4F5FE),
            bottom = IcyBlue,
            lip = Color(0x8072B2D6),
            border = Color.White.copy(alpha = 0.94f),
            shadow = Color(0x2E6CAED2),
            ink = Color(0xFF23536D)
        )
    }

    RegiPastelTone.MAUVE -> if (isDark) {
        PastelToneStyle(
            top = Color(0xFF4F3B63),
            bottom = Color(0xFF3E2D50),
            lip = Color(0xFF241830),
            border = Mauve.copy(alpha = 0.36f),
            shadow = Color(0x4A000000),
            ink = Color(0xFFF3E2FF)
        )
    } else {
        PastelToneStyle(
            top = Color(0xFFF6E7FF),
            bottom = Mauve,
            lip = Color(0x80B286D4),
            border = Color.White.copy(alpha = 0.94f),
            shadow = Color(0x2EA474C4),
            ink = Color(0xFF5B326C)
        )
    }

    RegiPastelTone.LEMON -> if (isDark) {
        PastelToneStyle(
            top = Color(0xFF53482E),
            bottom = Color(0xFF423822),
            lip = Color(0xFF292213),
            border = LemonChiffon.copy(alpha = 0.34f),
            shadow = Color(0x4A000000),
            ink = Color(0xFFFFF8CC)
        )
    } else {
        PastelToneStyle(
            top = Color(0xFFFFFBE2),
            bottom = LemonChiffon,
            lip = Color(0x85CCB970),
            border = Color.White.copy(alpha = 0.94f),
            shadow = Color(0x2EBCA45C),
            ink = Color(0xFF6E5114)
        )
    }

    RegiPastelTone.PINK -> if (isDark) {
        PastelToneStyle(
            top = Color(0xFF5D364B),
            bottom = Color(0xFF49293B),
            lip = Color(0xFF2C1622),
            border = BabyPink.copy(alpha = 0.36f),
            shadow = Color(0x4A000000),
            ink = Color(0xFFFFD8EA)
        )
    } else {
        PastelToneStyle(
            top = Color(0xFFFFE2F0),
            bottom = Color(0xFFFFB2D6),
            lip = Color(0x80D47EA8),
            border = Color.White.copy(alpha = 0.94f),
            shadow = Color(0x2ECC76A0),
            ink = Color(0xFF82254B)
        )
    }

    RegiPastelTone.NEUTRAL -> if (isDark) {
        PastelToneStyle(
            top = Color(0xFF3E354A),
            bottom = Color(0xFF322A3D),
            lip = Color(0xFF1C1624),
            border = Color.White.copy(alpha = 0.14f),
            shadow = Color(0x45000000),
            ink = Color(0xFFFFFAFD)
        )
    } else {
        PastelToneStyle(
            top = Color(0xFFFAF6FD),
            bottom = Color(0xFFF0E7F7),
            lip = Color(0x5CB69ACC),
            border = Color(0x4ABEA0D4),
            shadow = Color(0x1E82669B),
            ink = Color(0xFF342A3D)
        )
    }
}
