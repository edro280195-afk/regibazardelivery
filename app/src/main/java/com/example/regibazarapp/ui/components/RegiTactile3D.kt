package com.example.regibazarapp.ui.components

import android.graphics.BlurMaskFilter
import android.os.Build
import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.regibazarapp.ui.theme.BabyPink
import com.example.regibazarapp.ui.theme.FrostedMint
import com.example.regibazarapp.ui.theme.IcyBlue
import com.example.regibazarapp.ui.theme.LemonChiffon
import com.example.regibazarapp.ui.theme.Mauve
import com.example.regibazarapp.ui.theme.Poppins
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * ═══════════════════════════════════════════════════════════════════════
 *  REGI BAZAR 2026 — SISTEMA CUTE TACTILE 3D + SOFT NEUMORPHISM
 *
 *  Primitivas táctiles reutilizables construidas sobre Material Design 3
 *  y la paleta oficial de 5 tonos pastel:
 *    BabyPink (#ff99c8) · LemonChiffon (#fcf6bd) · FrostedMint (#d0f4de)
 *    IcyBlue (#a9def9) · Mauve (#e4c1f9)
 * ═══════════════════════════════════════════════════════════════════════
 */

enum class TactileFieldAccent {
    PINK_MAUVE,
    BLUE_MINT
}

enum class TactileParallaxFocus {
    NONE,
    PRIMARY,
    SECONDARY
}

enum class RegiBubbleButtonState {
    IDLE,
    LOADING,
    SUCCESS
}

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }
}

/**
 * Sombra suave coloreada (sin sombras grises sucias de Material elevation).
 */
fun Modifier.softColoredShadow(
    color: Color,
    cornerRadius: Dp = 24.dp,
    blurRadius: Dp = 20.dp,
    offsetX: Dp = 0.dp,
    offsetY: Dp = 8.dp,
    spread: Dp = 0.dp
): Modifier = drawBehind {
    if (color.alpha <= 0.001f || blurRadius <= 0.dp) return@drawBehind
    val blurPx = blurRadius.toPx().coerceAtLeast(1f)
    val spreadPx = spread.toPx()
    val cornerPx = cornerRadius.toPx()
    val left = offsetX.toPx() - spreadPx
    val top = offsetY.toPx() - spreadPx
    val right = size.width + offsetX.toPx() + spreadPx
    val bottom = size.height + offsetY.toPx() + spreadPx

    drawIntoCanvas { canvas ->
        val paint = Paint()
        val fw = paint.asFrameworkPaint().apply {
            isAntiAlias = true
            this.color = color.toArgb()
            maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
        }
        canvas.nativeCanvas.drawRoundRect(left, top, right, bottom, cornerPx, cornerPx, fw)
    }
}

/**
 * Fondo pastel luminoso tipo aurora + 4 esferas 3D clay periféricas
 * con deriva ultra-suave y paralaje reactivo al foco y al teclado.
 */
@Composable
fun RegiPastelAuroraBackdrop(
    isDark: Boolean,
    parallaxFocus: TactileParallaxFocus = TactileParallaxFocus.NONE,
    imeVisible: Boolean = false,
    reducedMotion: Boolean = rememberReducedMotion(),
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "regi-aurora")
    val driftRaw by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "regi-aurora-phase"
    )
    val phase = if (reducedMotion) 0f else driftRaw

    val focusEmailWeight by animateFloatAsState(
        targetValue = if (parallaxFocus == TactileParallaxFocus.PRIMARY) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
        label = "orb-focus-primary"
    )
    val focusPassWeight by animateFloatAsState(
        targetValue = if (parallaxFocus == TactileParallaxFocus.SECONDARY) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
        label = "orb-focus-secondary"
    )
    val imeProgress by animateFloatAsState(
        targetValue = if (imeVisible) 1f else 0f,
        animationSpec = tween(durationMillis = if (reducedMotion) 1 else 320, easing = FastOutSlowInEasing),
        label = "orb-ime-progress"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(if (isDark) Color(0xFF251F2B) else Color(0xFFFFFBF8))
    ) {
        val w = size.width
        val h = size.height
        val dx = sin(phase) * 14.dp.toPx()
        val dy = cos(phase) * 10.dp.toPx()

        // 1. Nubes aurora pastel (5 colores exactos aprobados)
        drawAuroraCloud(
            center = Offset(w * 0.08f + dx * 0.8f, h * 0.06f + dy * 0.6f),
            radius = w * 0.68f,
            color = BabyPink.copy(alpha = if (isDark) 0.23f else 0.50f)
        )
        drawAuroraCloud(
            center = Offset(w * 0.94f - dx * 0.7f, h * 0.09f + dy * 0.8f),
            radius = w * 0.70f,
            color = IcyBlue.copy(alpha = if (isDark) 0.22f else 0.56f)
        )
        drawAuroraCloud(
            center = Offset(w * 0.48f + dx * 0.5f, h * 0.21f - dy * 0.6f),
            radius = w * 0.72f,
            color = Mauve.copy(alpha = if (isDark) 0.24f else 0.48f)
        )
        drawAuroraCloud(
            center = Offset(w * 0.50f, h * 0.34f - imeProgress * h * 0.10f),
            radius = w * 0.82f,
            color = LemonChiffon.copy(alpha = if (isDark) 0.12f else 0.72f)
        )
        drawAuroraCloud(
            center = Offset(w * 0.08f, h * 0.38f - imeProgress * h * 0.08f),
            radius = w * 0.58f,
            color = FrostedMint.copy(alpha = if (isDark) 0.14f else 0.52f)
        )

        // 2. Cuatro esferas 3D clay periféricas súper limpias
        val float1 = sin(phase * 1.6f) * 6.dp.toPx()
        val float2 = cos(phase * 1.3f) * 7.dp.toPx()
        val float3 = sin(phase * 1.5f + 1.4f) * 5.dp.toPx()

        // Orb 1: BabyPink superior derecha
        val orb1Radius = 24.dp.toPx() * (1f + focusEmailWeight * 0.06f - imeProgress * 0.16f)
        drawClayOrb(
            center = Offset(
                x = w - 48.dp.toPx() - focusEmailWeight * 5.dp.toPx() + imeProgress * 10.dp.toPx(),
                y = h * 0.115f + float1 - focusEmailWeight * 6.dp.toPx() - imeProgress * 16.dp.toPx()
            ),
            radius = orb1Radius,
            highlight = if (isDark) Color(0xFFFFCCE5) else Color(0xFFFFF6FB),
            mid = if (isDark) Color(0xFFE082B2) else Color(0xFFFFCCE5),
            edge = if (isDark) Color(0xFF9D4E79) else BabyPink,
            shadowColor = if (isDark) BabyPink.copy(alpha = 0.18f) else Color(0x3EEB84B6),
            alpha = if (isDark) 0.76f else 0.86f
        )

        // Orb 2: Mauve superior izquierda (asomando suavemente del borde)
        val orb2Radius = 34.dp.toPx() * (1f + focusEmailWeight * 0.04f - imeProgress * 0.16f)
        drawClayOrb(
            center = Offset(
                x = 14.dp.toPx() + focusEmailWeight * 6.dp.toPx() - imeProgress * 16.dp.toPx(),
                y = h * 0.165f + float2 + focusEmailWeight * 4.dp.toPx() - imeProgress * 22.dp.toPx()
            ),
            radius = orb2Radius,
            highlight = if (isDark) Color(0xFFECD4FC) else Color(0xFFFAF4FF),
            mid = if (isDark) Color(0xFFB587DB) else Mauve,
            edge = if (isDark) Color(0xFF734C96) else Color(0xFFCFA0EE),
            shadowColor = if (isDark) Mauve.copy(alpha = 0.16f) else Color(0x36AD80D1),
            alpha = if (isDark) 0.74f else 0.80f
        )

        val lowerOrbAlpha = (1f - imeProgress * 1.4f).coerceIn(0f, 1f)
        if (lowerOrbAlpha > 0.02f) {
            // Orb 3: IcyBlue horizonte derecho
            drawClayOrb(
                center = Offset(
                    x = w - 10.dp.toPx() - focusPassWeight * 7.dp.toPx(),
                    y = h * 0.37f + float3 - focusPassWeight * 6.dp.toPx()
                ),
                radius = 26.dp.toPx() * (1f + focusPassWeight * 0.08f) * (0.7f + 0.3f * lowerOrbAlpha),
                highlight = if (isDark) Color(0xFFD2EEFD) else Color(0xFFF4FCFF),
                mid = if (isDark) Color(0xFF7DBCE0) else Color(0xFFC8ECFD),
                edge = if (isDark) Color(0xFF477A9E) else IcyBlue,
                shadowColor = if (isDark) IcyBlue.copy(alpha = 0.16f) else Color(0x3D72B8E0),
                alpha = (if (isDark) 0.76f else 0.84f) * lowerOrbAlpha
            )

            // Orb 4: FrostedMint perla pequeña horizonte izquierdo
            drawClayOrb(
                center = Offset(
                    x = 36.dp.toPx() + focusPassWeight * 6.dp.toPx(),
                    y = h * 0.362f - float1 * 0.8f - focusPassWeight * 4.dp.toPx()
                ),
                radius = 14.dp.toPx() * (1f + focusPassWeight * 0.10f) * (0.7f + 0.3f * lowerOrbAlpha),
                highlight = if (isDark) Color(0xFFDEF9E8) else Color(0xFFF8FFFB),
                mid = if (isDark) Color(0xFF86CFA8) else FrostedMint,
                edge = if (isDark) Color(0xFF498766) else Color(0xFFA6E5C0),
                shadowColor = if (isDark) FrostedMint.copy(alpha = 0.16f) else Color(0x406CBD91),
                alpha = (if (isDark) 0.78f else 0.90f) * lowerOrbAlpha
            )
        }
    }
}

private fun DrawScope.drawAuroraCloud(center: Offset, radius: Float, color: Color) {
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0f to color,
                0.48f to color.copy(alpha = color.alpha * 0.46f),
                1f to Color.Transparent
            ),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

private fun DrawScope.drawClayOrb(
    center: Offset,
    radius: Float,
    highlight: Color,
    mid: Color,
    edge: Color,
    shadowColor: Color,
    alpha: Float
) {
    if (radius <= 1f || alpha <= 0.01f) return
    // Sombra suave coloreada debajo de la esfera
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(shadowColor.copy(alpha = shadowColor.alpha * alpha), Color.Transparent),
            center = Offset(center.x, center.y + radius * 0.42f),
            radius = radius * 1.45f
        ),
        radius = radius * 1.45f,
        center = Offset(center.x, center.y + radius * 0.42f)
    )
    // Cuerpo 3D clay con foco de luz superior-izquierdo
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0f to highlight,
                0.46f to mid,
                1f to edge
            ),
            center = Offset(center.x - radius * 0.32f, center.y - radius * 0.34f),
            radius = radius * 1.38f
        ),
        radius = radius,
        center = center,
        alpha = alpha
    )
    // Brillo especular delicado en la curva superior izquierda
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.62f * alpha), Color.Transparent),
            center = Offset(center.x - radius * 0.24f, center.y - radius * 0.30f),
            radius = radius * 0.48f
        ),
        radius = radius * 0.48f,
        center = Offset(center.x - radius * 0.24f, center.y - radius * 0.30f)
    )
}

/**
 * Hoja inferior escultórica anclada al borde inferior (Material 3 + Soft Neumorphism).
 */
@Composable
fun RegiSculptedBottomSheet(
    isDark: Boolean,
    cornerRadius: Dp = 42.dp,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius)
    val surfaceBrush = remember(isDark) {
        if (isDark) {
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0f to Color(0xFF372F41),
                    0.35f to Color(0xFF31293A),
                    1f to Color(0xFF2B2433)
                )
            )
        } else {
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0f to Color(0xFAFFFEFC),
                    0.32f to Color(0xFFFFFDF9),
                    1f to Color(0xFFFDF9FF)
                )
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            // Sombra lavanda difuminada hacia arriba (100% suave, sin arcos ni líneas duras)
            .drawBehind {
                val radiusPx = cornerRadius.toPx()
                val blurPx = 30.dp.toPx()
                val liftShadow = if (isDark) Color(0x66000000) else Color(0x28966BB5)
                drawIntoCanvas { canvas ->
                    val shadowPaint = Paint().asFrameworkPaint().apply {
                        isAntiAlias = true
                        color = liftShadow.toArgb()
                        maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
                    }
                    canvas.nativeCanvas.drawRoundRect(
                        0f,
                        -6.dp.toPx(),
                        size.width,
                        size.height + 24.dp.toPx(),
                        radiusPx,
                        radiusPx,
                        shadowPaint
                    )
                }
            }
            .clip(shape)
            .background(surfaceBrush)
            .drawWithContent {
                drawContent()
                // Borde superior luminoso tipo porcelana 3D
                val topRimColor = if (isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.98f)
                val r = cornerRadius.toPx()
                val path = Path().apply {
                    addRoundRect(
                        RoundRect(
                            left = 0f,
                            top = 0f,
                            right = size.width,
                            bottom = size.height + r,
                            topLeftCornerRadius = CornerRadius(r, r),
                            topRightCornerRadius = CornerRadius(r, r)
                        )
                    )
                }
                clipPath(path) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colorStops = arrayOf(
                                0f to topRimColor,
                                0.08f to topRimColor.copy(alpha = if (isDark) 0.04f else 0.45f),
                                0.22f to Color.Transparent
                            ),
                            startY = 0f,
                            endY = 26.dp.toPx()
                        ),
                        size = Size(size.width, 26.dp.toPx())
                    )
                }
            },
        content = content
    )
}

/**
 * Mini cojín 3D pastel para el icono dentro de campos táctiles o tarjetas Bento.
 */
@Composable
fun RegiTactileIconPillow(
    icon: ImageVector,
    accent: TactileFieldAccent,
    isDark: Boolean,
    isFocused: Boolean,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.07f else 1f,
        animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMediumLow),
        label = "pillow-scale"
    )
    val liftY by animateDpAsState(
        targetValue = if (isFocused) (-1).dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "pillow-lift"
    )

    val corner = if (size >= 38.dp) 14.dp else 11.dp
    val shape = RoundedCornerShape(corner)

    val topColors = when (accent) {
        TactileFieldAccent.PINK_MAUVE -> if (isDark) {
            listOf(Color(0xFFF3BAD8), Color(0xFFDBB9F5))
        } else {
            listOf(Color(0xFFFFD4E9), Color(0xFFF1D9FC))
        }
        TactileFieldAccent.BLUE_MINT -> if (isDark) {
            listOf(Color(0xFFADDDF7), Color(0xFFB8ECD0))
        } else {
            listOf(Color(0xFFCCEBFD), Color(0xFFD4F7E4))
        }
    }
    val lipColor = when (accent) {
        TactileFieldAccent.PINK_MAUVE -> if (isDark) Color(0x8C844A80) else Color(0x7AD492CB)
        TactileFieldAccent.BLUE_MINT -> if (isDark) Color(0x8C407A8A) else Color(0x7A81C4D3)
    }
    val shadowColor = when (accent) {
        TactileFieldAccent.PINK_MAUVE -> if (isDark) Color(0x48000000) else Color(0x2EC784C3)
        TactileFieldAccent.BLUE_MINT -> if (isDark) Color(0x48000000) else Color(0x2E74BACB)
    }
    val iconTint = when (accent) {
        TactileFieldAccent.PINK_MAUVE -> if (isDark) Color(0xFF4F2C5C) else Color(0xFF704580)
        TactileFieldAccent.BLUE_MINT -> if (isDark) Color(0xFF1F4C5E) else Color(0xFF2F667A)
    }

    Box(
        modifier = modifier
            .size(width = size, height = size + 3.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationY = liftY.toPx()
            },
        contentAlignment = Alignment.TopCenter
    ) {
        // Base 3D mini clay (3.dp)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(size)
                .softColoredShadow(
                    color = shadowColor,
                    cornerRadius = corner,
                    blurRadius = 10.dp,
                    offsetY = 4.dp
                )
                .clip(shape)
                .background(lipColor)
        )
        // Cojín superior con brillo especular
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(size)
                .clip(shape)
                .background(Brush.linearGradient(topColors))
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = if (isDark) 0.42f else 0.88f),
                    shape = shape
                )
                .drawWithContent {
                    drawContent()
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isDark) 0.36f else 0.56f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = this.size.height * 0.42f
                        ),
                        topLeft = Offset(3.dp.toPx(), 2.dp.toPx()),
                        size = Size(this.size.width - 6.dp.toPx(), this.size.height * 0.38f),
                        cornerRadius = CornerRadius(corner.toPx() * 0.7f)
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(if (size >= 38.dp) 19.dp else 17.dp)
            )
        }
    }
}

/**
 * Campo táctil Soft Neumorphism sobre BasicTextField:
 * etiqueta externa limpia, pozo tallado en reposo, elevación luminosa al enfocar,
 * cojín 3D pastel, validación visual sutil y micro-vibración en error.
 */
@Composable
fun RegiTactileTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: ImageVector,
    accent: TactileFieldAccent,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    isError: Boolean = false,
    showValidCheck: Boolean = false,
    shakeTrigger: Int = 0,
    compactHeight: Boolean = false,
    reducedMotion: Boolean = rememberReducedMotion(),
    focusRequester: FocusRequester? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    onFocusChanged: (Boolean) -> Unit = {}
) {
    var isFocused by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    val view = LocalView.current

    // Micro-sacudida horizontal amortiguada en error
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0 && !reducedMotion) {
            shakeOffset.snapTo(0f)
            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 340
                    (-8f) at 60
                    (7f) at 135
                    (-4.5f) at 215
                    (2f) at 285
                    0f at 340
                }
            )
        }
    }

    val labelColor by animateColorAsState(
        targetValue = when {
            isError -> if (isDark) Color(0xFFFFB5D6) else Color(0xFF9D3458)
            isFocused && accent == TactileFieldAccent.PINK_MAUVE ->
                if (isDark) BabyPink else Color(0xFFB04F82)
            isFocused && accent == TactileFieldAccent.BLUE_MINT ->
                if (isDark) IcyBlue else Color(0xFF387796)
            else -> if (isDark) Color(0xFFDFD5E9) else Color(0xFF544562)
        },
        animationSpec = tween(180),
        label = "tactile-label-color"
    )
    val labelSlide by animateDpAsState(
        targetValue = if (isFocused && !reducedMotion) 3.dp else 0.dp,
        animationSpec = tween(200, easing = FastOutSlowInEasing),
        label = "tactile-label-slide"
    )

    val wellLiftY by animateDpAsState(
        targetValue = if (isFocused && !reducedMotion) (-2).dp else 0.dp,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "tactile-well-lift"
    )

    val wellHeight by animateDpAsState(
        targetValue = if (compactHeight) 54.dp else 62.dp,
        animationSpec = tween(if (reducedMotion) 1 else 260, easing = FastOutSlowInEasing),
        label = "tactile-well-height"
    )
    val wellRadius by animateDpAsState(
        targetValue = if (compactHeight) 19.dp else 22.dp,
        animationSpec = tween(if (reducedMotion) 1 else 260),
        label = "tactile-well-radius"
    )
    val pillowSize by animateDpAsState(
        targetValue = if (compactHeight) 34.dp else 40.dp,
        animationSpec = tween(if (reducedMotion) 1 else 260),
        label = "tactile-pillow-size"
    )

    val restingBg = when {
        isDark -> Color(0xFF27202F)
        accent == TactileFieldAccent.PINK_MAUVE -> Color(0xFFF6F0FA)
        else -> Color(0xFFEFF7FC)
    }
    val focusedBg = when {
        isDark && accent == TactileFieldAccent.PINK_MAUVE -> Color(0xFF2F2738)
        isDark -> Color(0xFF2C2838)
        else -> Color.White
    }
    val errorBg = if (isDark) Color(0xFF392431) else Color(0xFFFFF6FA)

    val wellBg by animateColorAsState(
        targetValue = when {
            isError -> errorBg
            isFocused -> focusedBg
            else -> restingBg
        },
        animationSpec = tween(200),
        label = "tactile-well-bg"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> if (isDark) BabyPink else Color(0xFFF380B3)
            isFocused && accent == TactileFieldAccent.PINK_MAUVE ->
                BabyPink.copy(alpha = if (isDark) 0.78f else 0.90f)
            isFocused && accent == TactileFieldAccent.BLUE_MINT ->
                IcyBlue.copy(alpha = if (isDark) 0.80f else 0.96f)
            isDark -> Color.White.copy(alpha = 0.09f)
            accent == TactileFieldAccent.PINK_MAUVE -> Color(0x3DBEA0D4)
            else -> Color(0x4784BEE0)
        },
        animationSpec = tween(200),
        label = "tactile-well-border"
    )

    val haloColor by animateColorAsState(
        targetValue = when {
            isError -> BabyPink.copy(alpha = if (isDark) 0.22f else 0.30f)
            isFocused && accent == TactileFieldAccent.PINK_MAUVE ->
                BabyPink.copy(alpha = if (isDark) 0.20f else 0.26f)
            isFocused && accent == TactileFieldAccent.BLUE_MINT ->
                IcyBlue.copy(alpha = if (isDark) 0.22f else 0.32f)
            else -> Color.Transparent
        },
        animationSpec = tween(220),
        label = "tactile-well-halo"
    )

    val focusShadowColor by animateColorAsState(
        targetValue = when {
            isError -> Color(0x24C45686)
            isFocused && isDark -> Color(0x52000000)
            isFocused && accent == TactileFieldAccent.PINK_MAUVE -> Color(0x24B076B2)
            isFocused && accent == TactileFieldAccent.BLUE_MINT -> Color(0x2968A9CE)
            else -> Color.Transparent
        },
        animationSpec = tween(220),
        label = "tactile-well-shadow"
    )

    val wellShape = RoundedCornerShape(wellRadius)
    val textColor = if (isDark) Color(0xFFFFFAFD) else Color(0xFF342A3D)
    val placeholderColor = if (isDark) Color(0xFF9B8EA8) else Color(0xFF988BA3)
    val cursorColor = when (accent) {
        TactileFieldAccent.PINK_MAUVE -> if (isDark) BabyPink else Color(0xFFC75B93)
        TactileFieldAccent.BLUE_MINT -> if (isDark) IcyBlue else Color(0xFF418DB0)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { translationX = shakeOffset.value.dp.toPx() },
        verticalArrangement = Arrangement.spacedBy(if (compactHeight) 6.dp else 8.dp)
    ) {
        Text(
            text = label,
            color = labelColor,
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.5.sp,
            letterSpacing = (-0.1).sp,
            modifier = Modifier
                .padding(start = 6.dp)
                .offset(x = labelSlide)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(wellHeight)
                .offset(y = wellLiftY)
                // Halo pastel suave exterior al enfocar o en error
                .drawBehind {
                    if (haloColor.alpha > 0.01f) {
                        val spreadPx = 4.dp.toPx()
                        val r = wellRadius.toPx() + spreadPx
                        drawRoundRect(
                            color = haloColor,
                            topLeft = Offset(-spreadPx, -spreadPx),
                            size = Size(size.width + spreadPx * 2f, size.height + spreadPx * 2f),
                            cornerRadius = CornerRadius(r, r)
                        )
                    }
                }
                .softColoredShadow(
                    color = focusShadowColor,
                    cornerRadius = wellRadius,
                    blurRadius = 20.dp,
                    offsetY = 10.dp
                )
                .clip(wellShape)
                .background(wellBg)
                // Sombra interior superior (efecto pozo tallado Soft Neumorphism en reposo)
                .drawWithContent {
                    drawContent()
                    if (!isFocused && !isError) {
                        val innerShadow = when {
                            isDark -> Color(0x5A000000)
                            accent == TactileFieldAccent.PINK_MAUVE -> Color(0x18604678)
                            else -> Color(0x18406882)
                        }
                        val innerHighlight = if (isDark) {
                            Color.White.copy(alpha = 0.06f)
                        } else {
                            Color.White.copy(alpha = 0.92f)
                        }
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(innerShadow, Color.Transparent),
                                startY = 0f,
                                endY = 11.dp.toPx()
                            ),
                            size = Size(size.width, 11.dp.toPx())
                        )
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, innerHighlight),
                                startY = size.height - 5.dp.toPx(),
                                endY = size.height
                            ),
                            topLeft = Offset(0f, size.height - 5.dp.toPx()),
                            size = Size(size.width, 5.dp.toPx())
                        )
                    }
                }
                .border(
                    width = if (isFocused || isError) 1.8.dp else 1.4.dp,
                    color = borderColor,
                    shape = wellShape
                )
                .padding(start = 10.dp, end = if (isPassword) 4.dp else 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RegiTactileIconPillow(
                    icon = icon,
                    accent = accent,
                    isDark = isDark,
                    isFocused = isFocused,
                    size = pillowSize
                )

                Spacer(Modifier.width(12.dp))

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = placeholderColor,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                            maxLines = 1
                        )
                    }

                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = textColor,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.5.sp,
                            letterSpacing = (-0.05).sp
                        ),
                        cursorBrush = SolidColor(cursorColor),
                        visualTransformation = if (isPassword && !passwordVisible) {
                            PasswordVisualTransformation()
                        } else {
                            VisualTransformation.None
                        },
                        keyboardOptions = keyboardOptions,
                        keyboardActions = keyboardActions,
                        modifier = Modifier
                            .fillMaxWidth()
                            .let { m -> if (focusRequester != null) m.focusRequester(focusRequester) else m }
                            .onFocusChanged { state ->
                                isFocused = state.isFocused
                                onFocusChanged(state.isFocused)
                            }
                    )
                }

                if (isPassword) {
                    val eyeInteraction = remember { MutableInteractionSource() }
                    val eyePressed by eyeInteraction.collectIsPressedAsState()
                    val eyeScale by animateFloatAsState(
                        targetValue = if (eyePressed) 0.86f else 1f,
                        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
                        label = "eye-scale"
                    )
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .graphicsLayer {
                                scaleX = eyeScale
                                scaleY = eyeScale
                            }
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(
                                interactionSource = eyeInteraction,
                                indication = null,
                                role = Role.Button,
                                onClickLabel = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña"
                            ) {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                passwordVisible = !passwordVisible
                            }
                            .semantics {
                                contentDescription = if (passwordVisible) {
                                    "Ocultar contraseña"
                                } else {
                                    "Mostrar contraseña"
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Rounded.VisibilityOff
                            } else {
                                Icons.Rounded.Visibility
                            },
                            contentDescription = null,
                            tint = if (isDark) Color(0xFFB4A6C2) else Color(0xFF8B7D99),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else {
                    val checkVisible = showValidCheck && !isError
                    val checkScale by animateFloatAsState(
                        targetValue = if (checkVisible) 1f else 0.4f,
                        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
                        label = "valid-check-scale"
                    )
                    val checkAlpha by animateFloatAsState(
                        targetValue = if (checkVisible) 1f else 0f,
                        animationSpec = tween(200),
                        label = "valid-check-alpha"
                    )
                    if (checkAlpha > 0.02f) {
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .graphicsLayer {
                                    scaleX = checkScale
                                    scaleY = checkScale
                                    alpha = checkAlpha
                                }
                                .softColoredShadow(
                                    color = Color(0x3D60B386),
                                    cornerRadius = 12.dp,
                                    blurRadius = 6.dp,
                                    offsetY = 2.dp
                                )
                                .clip(CircleShape)
                                .background(FrostedMint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color(0xFF256147),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Botón burbuja 3D principal de Regi Bazar («Entrar» y acciones primarias):
 * pedestal clay físico de 6.dp + cojín FrostedMint con brillo especular curvo,
 * hundimiento real de 5.dp al presionar, destello de preparación y micro-chispas en éxito.
 */
@Composable
fun RegiBubbleButton(
    text: String,
    loadingText: String = "Entrando…",
    successText: String = "¡Listo!",
    state: RegiBubbleButtonState = RegiBubbleButtonState.IDLE,
    isReady: Boolean = false,
    isDark: Boolean = false,
    compactHeight: Boolean = false,
    reducedMotion: Boolean = rememberReducedMotion(),
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val view = LocalView.current

    val pillHeight by animateDpAsState(
        targetValue = if (compactHeight) 56.dp else 62.dp,
        animationSpec = tween(if (reducedMotion) 1 else 260),
        label = "bubble-height"
    )
    val cornerRadius by animateDpAsState(
        targetValue = if (compactHeight) 21.dp else 24.dp,
        animationSpec = tween(if (reducedMotion) 1 else 260),
        label = "bubble-radius"
    )
    val extrusionDepth = 6.dp
    val pressOffset by animateDpAsState(
        targetValue = when {
            state == RegiBubbleButtonState.SUCCESS -> 1.dp
            isPressed && state == RegiBubbleButtonState.IDLE -> 5.dp
            else -> 0.dp
        },
        animationSpec = if (isPressed) {
            tween(durationMillis = if (reducedMotion) 1 else 75, easing = FastOutSlowInEasing)
        } else {
            spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMedium)
        },
        label = "bubble-press-offset"
    )
    val arrowShift by animateDpAsState(
        targetValue = if (isReady && !reducedMotion) 3.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow),
        label = "bubble-arrow-shift"
    )

    // Destello diagonal sutil cuando el formulario queda listo
    val glintProgress = remember { Animatable(-0.4f) }
    var previousReady by remember { mutableStateOf(false) }
    LaunchedEffect(isReady) {
        if (isReady && !previousReady && !reducedMotion) {
            glintProgress.snapTo(-0.4f)
            glintProgress.animateTo(
                targetValue = 1.4f,
                animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing)
            )
        }
        previousReady = isReady
    }

    // Micro-chispas pastel al entrar con éxito
    val sparkProgress = remember { Animatable(0f) }
    LaunchedEffect(state) {
        if (state == RegiBubbleButtonState.SUCCESS && !reducedMotion) {
            sparkProgress.snapTo(0f)
            sparkProgress.animateTo(1f, animationSpec = tween(540, easing = FastOutSlowInEasing))
        }
    }

    val shape = RoundedCornerShape(cornerRadius)
    val pedestalBrush = remember(isDark) {
        if (isDark) {
            Brush.horizontalGradient(listOf(Color(0xFF5DA480), Color(0xFF529874), Color(0xFF5DA480)))
        } else {
            Brush.horizontalGradient(listOf(Color(0xFF74C29A), Color(0xFF6ABB91), Color(0xFF74C29A)))
        }
    }
    val bodyBrush = remember(state) {
        if (state == RegiBubbleButtonState.SUCCESS) {
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0f to Color(0xFFDCFBE8),
                    0.50f to Color(0xFFB8EFD0),
                    1f to Color(0xFF99E2BC)
                )
            )
        } else {
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0f to Color(0xFFDCF8E8),
                    0.48f to Color(0xFFC8F2DA),
                    1f to Color(0xFFA6E6C4)
                )
            )
        }
    }

    val shadowAlpha = if (isPressed) 0.18f else if (isDark) 0.42f else 0.30f
    val shadowColor = if (isDark) Color.Black.copy(alpha = shadowAlpha) else Color(0xFF58AC80).copy(alpha = shadowAlpha)
    val inkMint = Color(0xFF1D4434)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(pillHeight + extrusionDepth),
        contentAlignment = Alignment.TopCenter
    ) {
        // Capa 1: Pedestal físico 3D fijo debajo del botón
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(pillHeight)
                .softColoredShadow(
                    color = shadowColor,
                    cornerRadius = cornerRadius,
                    blurRadius = if (isPressed) 10.dp else 22.dp,
                    offsetY = if (isPressed) 4.dp else 12.dp
                )
                .clip(shape)
                .background(pedestalBrush)
        )

        // Capa 2: Cojín burbuja 3D presionable
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = pressOffset)
                .fillMaxWidth()
                .height(pillHeight)
                .clip(shape)
                .background(bodyBrush)
                .border(
                    width = 1.5.dp,
                    color = if (isDark) Color.White.copy(alpha = 0.45f) else Color(0x7384CCA6),
                    shape = shape
                )
                .drawWithContent {
                    // Brillo especular curvo tipo burbuja / malvavisco en la parte superior
                    val sheenInsetX = 16.dp.toPx()
                    val sheenHeight = 20.dp.toPx()
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.62f), Color.Transparent),
                            startY = 3.dp.toPx(),
                            endY = 3.dp.toPx() + sheenHeight
                        ),
                        topLeft = Offset(sheenInsetX, 3.dp.toPx()),
                        size = Size(size.width - sheenInsetX * 2f, sheenHeight),
                        cornerRadius = CornerRadius(16.dp.toPx(), 14.dp.toPx())
                    )
                    // Borde interior superior luminoso + sombra curva inferior mint
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.82f), Color.Transparent),
                            startY = 0f,
                            endY = 3.5.dp.toPx()
                        ),
                        size = Size(size.width, 3.5.dp.toPx())
                    )
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0x3D4AA072)),
                            startY = size.height - 8.dp.toPx(),
                            endY = size.height
                        ),
                        topLeft = Offset(0f, size.height - 8.dp.toPx()),
                        size = Size(size.width, 8.dp.toPx())
                    )

                    // Destello diagonal al completar el formulario
                    val gp = glintProgress.value
                    if (gp > -0.35f && gp < 1.35f) {
                        val centerX = size.width * gp
                        val band = size.width * 0.34f
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.52f),
                                    Color.Transparent
                                ),
                                start = Offset(centerX - band, 0f),
                                end = Offset(centerX + band, size.height)
                            )
                        )
                    }

                    drawContent()
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = state == RegiBubbleButtonState.IDLE,
                    role = Role.Button
                ) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                    } else {
                        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    }
                    onClick()
                },
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = state,
                transitionSpec = {
                    (fadeIn(tween(150)) + scaleIn(initialScale = 0.92f, animationSpec = tween(160))) togetherWith
                        (fadeOut(tween(110)) + scaleOut(targetScale = 0.94f, animationSpec = tween(110)))
                },
                label = "bubble-cta-content"
            ) { currentState ->
                when (currentState) {
                    RegiBubbleButtonState.IDLE -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = text,
                                color = inkMint,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.5.sp,
                                letterSpacing = (-0.15).sp
                            )
                            Box(
                                modifier = Modifier
                                    .size(25.dp)
                                    .offset(x = arrowShift)
                                    .clip(CircleShape)
                                    .background(inkMint.copy(alpha = if (isReady) 0.15f else 0.10f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = inkMint,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    RegiBubbleButtonState.LOADING -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TactileLoadingDots(color = inkMint, reducedMotion = reducedMotion)
                            Text(
                                text = loadingText,
                                color = inkMint,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }

                    RegiBubbleButtonState.SUCCESS -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = inkMint,
                                modifier = Modifier.size(21.dp)
                            )
                            Text(
                                text = successText,
                                color = inkMint,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.5.sp
                            )
                        }
                    }
                }
            }
        }

        // Capa 3: Micro-chispas pastel al confirmar acceso
        if (state == RegiBubbleButtonState.SUCCESS && !reducedMotion && sparkProgress.value in 0.01f..0.99f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = sparkProgress.value
                val alpha = (1f - p).coerceIn(0f, 1f)
                val cx = size.width * 0.5f
                val cy = size.height * 0.45f
                val sparks = listOf(
                    Triple(BabyPink, -110.dp.toPx(), -36.dp.toPx()),
                    Triple(LemonChiffon, -52.dp.toPx(), -46.dp.toPx()),
                    Triple(IcyBlue, 54.dp.toPx(), -44.dp.toPx()),
                    Triple(Mauve, 112.dp.toPx(), -34.dp.toPx()),
                    Triple(FrostedMint, -84.dp.toPx(), 28.dp.toPx()),
                    Triple(BabyPink, 88.dp.toPx(), 28.dp.toPx())
                )
                sparks.forEach { (color, tx, ty) ->
                    val r = (4.5.dp.toPx()) * (0.6f + 0.5f * p)
                    drawCircle(
                        color = color.copy(alpha = alpha),
                        radius = r,
                        center = Offset(cx + tx * p, cy + ty * p)
                    )
                }
            }
        }
    }
}

@Composable
private fun TactileLoadingDots(
    color: Color,
    reducedMotion: Boolean
) {
    val infinite = rememberInfiniteTransition(label = "bubble-loading-dots")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 720, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bubble-dots-phase"
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0..2) {
            val offsetY = if (reducedMotion) {
                0f
            } else {
                val wave = sin(phase - i * 0.9f).coerceAtLeast(0f)
                -wave * 5f
            }
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .offset(y = offsetY.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = if (offsetY < -1.5f) 1f else 0.65f))
            )
        }
    }
}
