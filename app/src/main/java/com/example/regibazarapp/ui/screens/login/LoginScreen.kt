package com.example.regibazarapp.ui.screens.login

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.regibazarapp.R
import com.example.regibazarapp.ui.components.RegiBubbleButton
import com.example.regibazarapp.ui.components.RegiBubbleButtonState
import com.example.regibazarapp.ui.components.RegiPastelAuroraBackdrop
import com.example.regibazarapp.ui.components.RegiSculptedBottomSheet
import com.example.regibazarapp.ui.components.RegiTactileTextField
import com.example.regibazarapp.ui.components.TactileFieldAccent
import com.example.regibazarapp.ui.components.TactileParallaxFocus
import com.example.regibazarapp.ui.components.rememberReducedMotion
import com.example.regibazarapp.ui.theme.BabyPink
import com.example.regibazarapp.ui.theme.IcyBlue
import com.example.regibazarapp.ui.theme.Mauve
import com.example.regibazarapp.ui.theme.Poppins
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val EmailPattern = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    loginViewModel: LoginViewModel = viewModel()
) {
    val uiState by loginViewModel.uiState.collectAsStateWithLifecycle()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val reducedMotion = rememberReducedMotion()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    val emailFocusRequester = remember { FocusRequester() }
    val passwordFocusRequester = remember { FocusRequester() }

    var parallaxFocus by remember { mutableStateOf(TactileParallaxFocus.NONE) }
    var emailShakeTrigger by remember { mutableIntStateOf(0) }
    var passwordShakeTrigger by remember { mutableIntStateOf(0) }
    var emailErrorHighlight by remember { mutableStateOf(false) }
    var passwordErrorHighlight by remember { mutableStateOf(false) }
    var showSuccessState by remember { mutableStateOf(false) }

    // Micro-rebote clay 3D al tocar el logotipo o al completar acceso
    val logoSquishX = remember { Animatable(1f) }
    val logoSquishY = remember { Animatable(1f) }

    fun triggerLogoSquish() {
        if (reducedMotion) return
        scope.launch {
            launch {
                logoSquishX.snapTo(1f)
                logoSquishX.animateTo(
                    targetValue = 1f,
                    animationSpec = keyframes {
                        durationMillis = 440
                        1.05f at 120
                        0.97f at 255
                        1.01f at 360
                        1f at 440
                    }
                )
            }
            launch {
                logoSquishY.snapTo(1f)
                logoSquishY.animateTo(
                    targetValue = 1f,
                    animationSpec = keyframes {
                        durationMillis = 440
                        0.94f at 120
                        1.04f at 255
                        0.99f at 360
                        1f at 440
                    }
                )
            }
        }
    }

    // Reacción táctil cuando ViewModel reporta un error de validación o credenciales
    LaunchedEffect(uiState.error) {
        val err = uiState.error
        if (err != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                view.performHapticFeedback(HapticFeedbackConstants.REJECT)
            } else {
                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            }
            when {
                uiState.email.isBlank() -> {
                    emailErrorHighlight = true
                    passwordErrorHighlight = false
                    emailShakeTrigger++
                    runCatching { emailFocusRequester.requestFocus() }
                }
                uiState.password.isBlank() -> {
                    emailErrorHighlight = false
                    passwordErrorHighlight = true
                    passwordShakeTrigger++
                    runCatching { passwordFocusRequester.requestFocus() }
                }
                else -> {
                    emailErrorHighlight = true
                    passwordErrorHighlight = true
                    passwordShakeTrigger++
                }
            }
        } else {
            emailErrorHighlight = false
            passwordErrorHighlight = false
        }
    }

    // Celebración breve y navegación al iniciar sesión con éxito
    LaunchedEffect(uiState.loginResult) {
        if (uiState.loginResult == LoginResult.SUCCESS) {
            showSuccessState = true
            triggerLogoSquish()
            if (!reducedMotion) {
                delay(380)
            }
            onLoginSuccess()
        }
    }

    val imeVisible = WindowInsets.isImeVisible

    val emailLooksValid = remember(uiState.email) {
        EmailPattern.matches(uiState.email.trim())
    }
    val formReady = uiState.email.isNotBlank() && uiState.password.isNotBlank()

    val buttonState = when {
        showSuccessState -> RegiBubbleButtonState.SUCCESS
        uiState.isLoading -> RegiBubbleButtonState.LOADING
        else -> RegiBubbleButtonState.IDLE
    }

    fun submitLogin() {
        val trimmedEmail = uiState.email.trim()
        if (trimmedEmail.isBlank()) {
            emailErrorHighlight = true
            passwordErrorHighlight = false
            emailShakeTrigger++
            runCatching { emailFocusRequester.requestFocus() }
            loginViewModel.login()
            return
        }
        if (uiState.password.isBlank()) {
            emailErrorHighlight = false
            passwordErrorHighlight = true
            passwordShakeTrigger++
            runCatching { passwordFocusRequester.requestFocus() }
            loginViewModel.login()
            return
        }
        focusManager.clearFocus()
        keyboardController?.hide()
        loginViewModel.login()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Fondo aurora pastel edge-to-edge + esferas clay 3D periféricas
        RegiPastelAuroraBackdrop(
            isDark = isDark,
            parallaxFocus = parallaxFocus,
            imeVisible = imeVisible,
            reducedMotion = reducedMotion
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            val isCompactHeight = maxHeight < 660.dp || imeVisible
            val sheetCorner by animateDpAsState(
                targetValue = if (isCompactHeight) 34.dp else 44.dp,
                animationSpec = tween(if (reducedMotion) 1 else 280, easing = FastOutSlowInEasing),
                label = "login-sheet-corner"
            )
            val logoScale by animateFloatAsState(
                targetValue = when {
                    imeVisible -> 0.78f
                    maxHeight < 680.dp -> 0.88f
                    else -> 1f
                },
                animationSpec = tween(if (reducedMotion) 1 else 300, easing = FastOutSlowInEasing),
                label = "login-logo-scale"
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ── ZONA A: Escenario luminoso del logotipo transparente (Elemento 1 de 4) ──
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .statusBarsPadding()
                        .padding(
                            horizontal = 16.dp,
                            vertical = if (isCompactHeight) 4.dp else 16.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // Halo lechoso detrás del lockup para máxima legibilidad e integración orgánica
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .height(if (isCompactHeight) 110.dp else 164.dp)
                    ) {
                        val center = Offset(size.width * 0.5f, size.height * 0.5f)
                        val radius = size.width * 0.54f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colorStops = if (isDark) {
                                    arrayOf(
                                        0f to Mauve.copy(alpha = 0.17f),
                                        0.52f to IcyBlue.copy(alpha = 0.06f),
                                        1f to Color.Transparent
                                    )
                                } else {
                                    arrayOf(
                                        0f to Color(0xE8FFFDFA),
                                        0.50f to Color(0x70FFFDFA),
                                        1f to Color.Transparent
                                    )
                                },
                                center = center,
                                radius = radius
                            ),
                            radius = radius,
                            center = center
                        )
                    }

                    Image(
                        painter = painterResource(R.drawable.regibazar_logo_lockup),
                        contentDescription = "Logotipo de Regi Bazar",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth(0.94f)
                            .widthIn(max = 368.dp)
                            .aspectRatio(3f)
                            .graphicsLayer {
                                // Compensación óptica leve por el margen asimétrico del PNG
                                translationX = (-4).dp.toPx()
                                scaleX = logoScale * logoSquishX.value
                                scaleY = logoScale * logoSquishY.value
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                triggerLogoSquish()
                            }
                    )
                }

                // ── ZONA B: Hoja táctil escultórica anclada a la zona del pulgar ──
                RegiSculptedBottomSheet(
                    isDark = isDark,
                    cornerRadius = sheetCorner
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .navigationBarsPadding()
                            .padding(
                                start = 26.dp,
                                end = 26.dp,
                                top = if (isCompactHeight) 24.dp else 44.dp,
                                bottom = if (imeVisible) 18.dp else 40.dp
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 420.dp),
                            verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 15.dp else 22.dp)
                        ) {
                            // ── Elemento 2 de 4: Correo ──
                            RegiTactileTextField(
                                value = uiState.email,
                                onValueChange = {
                                    emailErrorHighlight = false
                                    passwordErrorHighlight = false
                                    loginViewModel.onEmailChange(it)
                                },
                                label = "Correo",
                                placeholder = "correo@regibazar.com",
                                icon = Icons.Rounded.Email,
                                accent = TactileFieldAccent.PINK_MAUVE,
                                isDark = isDark,
                                isError = emailErrorHighlight,
                                showValidCheck = emailLooksValid,
                                shakeTrigger = emailShakeTrigger,
                                compactHeight = isCompactHeight,
                                reducedMotion = reducedMotion,
                                focusRequester = emailFocusRequester,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Email,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(
                                    onNext = { runCatching { passwordFocusRequester.requestFocus() } }
                                ),
                                onFocusChanged = { focused ->
                                    if (focused) {
                                        parallaxFocus = TactileParallaxFocus.PRIMARY
                                    } else if (parallaxFocus == TactileParallaxFocus.PRIMARY) {
                                        parallaxFocus = TactileParallaxFocus.NONE
                                    }
                                }
                            )

                            // ── Elemento 3 de 4: Contraseña ──
                            RegiTactileTextField(
                                value = uiState.password,
                                onValueChange = {
                                    emailErrorHighlight = false
                                    passwordErrorHighlight = false
                                    loginViewModel.onPasswordChange(it)
                                },
                                label = "Contraseña",
                                placeholder = "Tu contraseña",
                                icon = Icons.Rounded.Lock,
                                accent = TactileFieldAccent.BLUE_MINT,
                                isDark = isDark,
                                isPassword = true,
                                isError = passwordErrorHighlight,
                                shakeTrigger = passwordShakeTrigger,
                                compactHeight = isCompactHeight,
                                reducedMotion = reducedMotion,
                                focusRequester = passwordFocusRequester,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { submitLogin() }
                                ),
                                onFocusChanged = { focused ->
                                    if (focused) {
                                        parallaxFocus = TactileParallaxFocus.SECONDARY
                                    } else if (parallaxFocus == TactileParallaxFocus.SECONDARY) {
                                        parallaxFocus = TactileParallaxFocus.NONE
                                    }
                                }
                            )

                            // Aviso de error colapsable en pastel rosa (solo aparece si falla validación/acceso)
                            AnimatedVisibility(
                                visible = uiState.error != null,
                                enter = expandVertically(tween(220, easing = FastOutSlowInEasing)) +
                                    fadeIn(tween(180)),
                                exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
                            ) {
                                val errShape = RoundedCornerShape(15.dp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(errShape)
                                        .background(
                                            BabyPink.copy(alpha = if (isDark) 0.16f else 0.20f)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = BabyPink.copy(alpha = if (isDark) 0.42f else 0.52f),
                                            shape = errShape
                                        )
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = if (isDark) Color(0xFFFFC2DE) else Color(0xFF9D3458),
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Text(
                                        text = uiState.error.orEmpty(),
                                        color = if (isDark) Color(0xFFFFC2DE) else Color(0xFF9D3458),
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        lineHeight = 17.sp
                                    )
                                }
                            }

                            Spacer(Modifier.height(if (isCompactHeight) 2.dp else 6.dp))

                            // ── Elemento 4 de 4: Botón burbuja 3D Entrar ──
                            RegiBubbleButton(
                                text = "Entrar",
                                loadingText = "Entrando…",
                                successText = "¡Listo!",
                                state = buttonState,
                                isReady = formReady,
                                isDark = isDark,
                                compactHeight = isCompactHeight,
                                reducedMotion = reducedMotion,
                                onClick = { submitLogin() }
                            )
                        }
                    }
                }
            }
        }
    }
}
