package com.example.regibazarapp.ui.screens.routebuilder

import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.EditLocationAlt
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.regibazarapp.data.models.AvailableTandaDto
import com.example.regibazarapp.data.models.OrderSummaryDto
import com.example.regibazarapp.data.models.RoutePackageRequirementDto
import com.example.regibazarapp.ui.components.RegiCarvedWell
import com.example.regibazarapp.ui.components.RegiCompactBubbleButton
import com.example.regibazarapp.ui.components.RegiPastelTone
import com.example.regibazarapp.ui.components.RegiTactilePalette
import com.example.regibazarapp.ui.theme.BabyPink
import com.example.regibazarapp.ui.theme.FrostedMint
import com.example.regibazarapp.ui.theme.IcyBlue
import com.example.regibazarapp.ui.theme.LemonChiffon
import com.example.regibazarapp.ui.theme.Mauve
import com.example.regibazarapp.ui.theme.Poppins
import com.example.regibazarapp.ui.utils.formatRouteMoney

private val CamiQuickPrompts = listOf(
    "Todos los pedidos de hoy",
    "Zona Poniente",
    "Zona Oriente y Centro",
    "Solo pedidos con saldo pendiente",
    "Todos los reintentos"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun CamiBuilderSheet(
    initialCommand: String,
    isProcessing: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    onDismiss: () -> Unit,
    onListen: () -> Unit,
    onApply: (String) -> Unit
) {
    var command by remember(initialCommand) { mutableStateOf(initialCommand) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = t.sheetTop,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                if (isDark) listOf(Color(0xFF563E6D), Color(0xFF3E2D52))
                                else listOf(Color(0xFFF6E6FF), Mauve)
                            )
                        )
                        .border(1.3.dp, Color.White.copy(alpha = if (isDark) 0.16f else 0.9f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = t.inkPlum,
                        modifier = Modifier.size(23.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Armar con C.A.M.I.",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = t.ink
                    )
                    Text(
                        text = "Dicta clientas, colonias o criterios de selección",
                        fontFamily = Poppins,
                        fontSize = 12.sp,
                        color = t.inkSecondary
                    )
                }
            }

            // Botón táctil grande de voz
            RegiCompactBubbleButton(
                text = "Dictar por micrófono",
                icon = Icons.Rounded.Mic,
                tone = RegiPastelTone.MAUVE,
                isDark = isDark,
                enabled = !isProcessing,
                height = 48.dp,
                cornerRadius = 18.dp,
                onClick = onListen,
                modifier = Modifier.fillMaxWidth()
            )

            // Pozo de texto tallado
            RegiCarvedWell(
                isDark = isDark,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth().heightIn(min = 68.dp)) {
                    if (command.isBlank()) {
                        Text(
                            text = "Ej. «Incluye a Laura, Sofía y todas las del Poniente que deban saldo»",
                            fontFamily = Poppins,
                            fontSize = 13.sp,
                            color = t.inkMuted
                        )
                    }
                    BasicTextField(
                        value = command,
                        onValueChange = { command = it },
                        textStyle = TextStyle(
                            color = t.ink,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp
                        ),
                        cursorBrush = SolidColor(if (isDark) Mauve else Color(0xFFB04F82)),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Sugerencias rápidas
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "SUGERENCIAS RÁPIDAS",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    letterSpacing = 0.6.sp,
                    color = t.inkMuted
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    CamiQuickPrompts.forEach { prompt ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isDark) Color(0xFF3A3147) else Color(0xFFF6EFFB)
                                )
                                .border(
                                    1.dp,
                                    if (isDark) Mauve.copy(alpha = 0.22f) else Mauve.copy(alpha = 0.55f),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { command = prompt }
                                .padding(horizontal = 11.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = prompt,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                color = t.inkPlum
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RegiCompactBubbleButton(
                    text = "Cerrar",
                    tone = RegiPastelTone.NEUTRAL,
                    isDark = isDark,
                    height = 48.dp,
                    cornerRadius = 18.dp,
                    onClick = onDismiss,
                    modifier = Modifier.weight(0.75f)
                )
                RegiCompactBubbleButton(
                    text = "Aplicar selección",
                    icon = Icons.Rounded.AutoAwesome,
                    tone = RegiPastelTone.MINT,
                    isDark = isDark,
                    enabled = command.isNotBlank() && !isProcessing,
                    isLoading = isProcessing,
                    height = 48.dp,
                    cornerRadius = 18.dp,
                    onClick = { onApply(command.trim()) },
                    modifier = Modifier.weight(1.35f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun QuickBagCountSheet(
    order: OrderSummaryDto,
    isSaving: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    val view = LocalView.current
    var count by remember(order.id) {
        mutableIntStateOf((order.totalPackages ?: 1).coerceIn(0, 50))
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { if (!isSaving) onDismiss() },
        sheetState = sheetState,
        containerColor = t.sheetTop,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(
                            Brush.linearGradient(
                                if (isDark) listOf(Color(0xFF564A2E), Color(0xFF423822))
                                else listOf(Color(0xFFFFFBE2), LemonChiffon)
                            )
                        )
                        .border(1.2.dp, Color.White.copy(alpha = if (isDark) 0.14f else 0.9f), RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ShoppingBag,
                        contentDescription = null,
                        tint = t.inkAmber,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bolsas · ${order.clientName}",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = t.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Pedido #${order.id} · ${orderProductSummary(order)}",
                        fontFamily = Poppins,
                        fontSize = 12.sp,
                        color = t.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Opciones rápidas 1-tap: Sin bolsas, 1, 2, 3, 4, 5
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                listOf(0 to "Sin", 1 to "1", 2 to "2", 3 to "3", 4 to "4", 5 to "5").forEach { (value, label) ->
                    val selected = count == value
                    val bg by animateColorAsState(
                        targetValue = when {
                            selected && value == 0 -> if (isDark) Color(0xFF4C3C5E) else Mauve
                            selected -> if (isDark) Color(0xFF3A604E) else FrostedMint
                            else -> if (isDark) Color(0xFF332B3E) else Color(0xFFF6F1FA)
                        },
                        animationSpec = tween(140),
                        label = "bag-quick-bg"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(bg)
                            .border(
                                width = if (selected) 1.6.dp else 1.dp,
                                color = if (selected) (if (value == 0) t.inkPlum.copy(alpha = 0.45f) else t.inkMint.copy(alpha = 0.45f))
                                else t.wellBorder,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable(enabled = !isSaving) {
                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                count = value
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = when {
                                selected && value == 0 -> t.inkPlum
                                selected -> t.inkMint
                                else -> t.inkSecondary
                            }
                        )
                    }
                }
            }

            // Stepper preciso para 6+ bolsas
            RegiCarvedWell(
                isDark = isDark,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (count == 0) "Va sin bolsas" else "$count ${if (count == 1) "bolsa confirmada" else "bolsas confirmadas"}",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        color = t.ink
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StepperOrb(
                            icon = Icons.Rounded.Remove,
                            enabled = count > 0 && !isSaving,
                            isDark = isDark,
                            t = t,
                            onClick = { count = (count - 1).coerceAtLeast(0) }
                        )
                        Text(
                            text = "$count",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = t.ink
                        )
                        StepperOrb(
                            icon = Icons.Rounded.Add,
                            enabled = count < 50 && !isSaving,
                            isDark = isDark,
                            t = t,
                            onClick = { count = (count + 1).coerceAtMost(50) }
                        )
                    }
                }
            }

            RegiCompactBubbleButton(
                text = if (count == 0) "Confirmar sin bolsas" else "Guardar $count ${if (count == 1) "bolsa" else "bolsas"}",
                icon = Icons.Rounded.Check,
                tone = RegiPastelTone.MINT,
                isDark = isDark,
                isLoading = isSaving,
                enabled = !isSaving,
                height = 50.dp,
                cornerRadius = 19.dp,
                onClick = { onSave(count) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SelectionReviewSheet(
    selectedOrders: List<OrderSummaryDto>,
    selectedTandas: List<AvailableTandaDto>,
    summary: RouteBuilderSelectionSummary,
    isDark: Boolean,
    t: RegiTactilePalette,
    onDismiss: () -> Unit,
    onRemoveOrder: (Int) -> Unit,
    onRemoveTanda: (String) -> Unit,
    onClearAll: () -> Unit,
    onOpenPreview: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = t.sheetTop,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tu selección (${summary.selectedStops})",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = t.ink
                    )
                    Text(
                        text = "${formatRouteMoney(summary.expectedCollection)} por cobrar · ${summary.selectedOrders} pedidos, ${summary.selectedTandas} tandas",
                        fontFamily = Poppins,
                        fontSize = 12.sp,
                        color = t.inkSecondary
                    )
                }
                if (summary.selectedStops > 0) {
                    TextButton(onClick = {
                        onClearAll()
                        onDismiss()
                    }) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = null,
                            tint = t.inkRose,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Limpiar",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = t.inkRose
                        )
                    }
                }
            }

            if (selectedOrders.isEmpty() && selectedTandas.isEmpty()) {
                RegiCarvedWell(isDark = isDark, contentPadding = PaddingValues(18.dp)) {
                    Text(
                        text = "Aún no has seleccionado pedidos ni tandas.",
                        fontFamily = Poppins,
                        fontSize = 13.sp,
                        color = t.inkSecondary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(selectedOrders, key = { "sel-order-${it.id}" }) { order ->
                        val payment = remember(order) { orderCandidatePaymentInfo(order) }
                        RegiCarvedWell(
                            isDark = isDark,
                            cornerRadius = 16.dp,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = order.clientName,
                                            fontFamily = Poppins,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            color = t.ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Text(
                                            text = "#${order.id}",
                                            fontFamily = Poppins,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp,
                                            color = t.inkMuted
                                        )
                                        if (order.isFailedRetry) {
                                            Icon(
                                                imageVector = Icons.Rounded.Replay,
                                                contentDescription = "Reintento",
                                                tint = t.inkRose,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = buildString {
                                            append(payment.label)
                                            if (!order.hasCoordinates) append(" · Sin GPS")
                                            if (!order.packagesConfirmed) append(" · Sin bolsas")
                                        },
                                        fontFamily = Poppins,
                                        fontSize = 11.sp,
                                        color = if (!order.hasCoordinates || !order.packagesConfirmed) t.inkAmber else t.inkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(BabyPink.copy(alpha = if (isDark) 0.22f else 0.30f))
                                        .clickable { onRemoveOrder(order.id) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Quitar",
                                        tint = t.inkRose,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    items(selectedTandas, key = { "sel-tanda-${it.tandaParticipantId}" }) { tanda ->
                        RegiCarvedWell(
                            isDark = isDark,
                            cornerRadius = 16.dp,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${tanda.clientName} · Tanda",
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = t.inkPlum,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${tanda.tandaName} · Sem ${tanda.week}/${tanda.totalWeeks}" +
                                            if (!tanda.hasCoordinates) " · Sin GPS" else "",
                                        fontFamily = Poppins,
                                        fontSize = 11.sp,
                                        color = t.inkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(BabyPink.copy(alpha = if (isDark) 0.22f else 0.30f))
                                        .clickable { onRemoveTanda(tanda.tandaParticipantId) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Quitar tanda",
                                        tint = t.inkRose,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (summary.selectedStops > 0) {
                RegiCompactBubbleButton(
                    text = "Ver preview y mapa",
                    tone = RegiPastelTone.BLUE,
                    isDark = isDark,
                    height = 48.dp,
                    cornerRadius = 18.dp,
                    onClick = {
                        onDismiss()
                        onOpenPreview()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddressCaptureSheet(
    dialogKey: String,
    clientName: String,
    currentAddress: String?,
    currentInstructions: String?,
    isSaving: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var address by remember(dialogKey) { mutableStateOf(currentAddress.orEmpty()) }
    var instructions by remember(dialogKey) { mutableStateOf(currentInstructions.orEmpty()) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { if (!isSaving) onDismiss() },
        sheetState = sheetState,
        containerColor = t.sheetTop,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(
                            Brush.linearGradient(
                                if (isDark) listOf(Color(0xFF3A5268), Color(0xFF2B4054))
                                else listOf(Color(0xFFE4F5FE), IcyBlue)
                            )
                        )
                        .border(1.2.dp, Color.White.copy(alpha = if (isDark) 0.14f else 0.9f), RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EditLocationAlt,
                        contentDescription = null,
                        tint = t.inkBlue,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ubicación · $clientName",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = t.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Se geocodificará automáticamente en Nuevo Laredo",
                        fontFamily = Poppins,
                        fontSize = 11.5.sp,
                        color = t.inkSecondary
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "DIRECCIÓN COMPLETA",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    letterSpacing = 0.6.sp,
                    color = t.inkMuted
                )
                RegiCarvedWell(isDark = isDark, cornerRadius = 16.dp, contentPadding = PaddingValues(13.dp)) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (address.isBlank()) {
                            Text(
                                text = "Calle, número y colonia...",
                                fontFamily = Poppins,
                                fontSize = 13.sp,
                                color = t.inkMuted
                            )
                        }
                        BasicTextField(
                            value = address,
                            onValueChange = { address = it },
                            textStyle = TextStyle(
                                color = t.ink,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.5.sp
                            ),
                            cursorBrush = SolidColor(if (isDark) IcyBlue else Color(0xFF23536D)),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "REFERENCIAS O INDICACIONES (OPCIONAL)",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    letterSpacing = 0.6.sp,
                    color = t.inkMuted
                )
                RegiCarvedWell(isDark = isDark, cornerRadius = 16.dp, contentPadding = PaddingValues(13.dp)) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (instructions.isBlank()) {
                            Text(
                                text = "Casa blanca con portón negro, tocar timbre...",
                                fontFamily = Poppins,
                                fontSize = 13.sp,
                                color = t.inkMuted
                            )
                        }
                        BasicTextField(
                            value = instructions,
                            onValueChange = { instructions = it },
                            textStyle = TextStyle(
                                color = t.ink,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.5.sp
                            ),
                            cursorBrush = SolidColor(if (isDark) IcyBlue else Color(0xFF23536D)),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RegiCompactBubbleButton(
                    text = "Cancelar",
                    tone = RegiPastelTone.NEUTRAL,
                    isDark = isDark,
                    enabled = !isSaving,
                    height = 48.dp,
                    cornerRadius = 18.dp,
                    onClick = onDismiss,
                    modifier = Modifier.weight(0.75f)
                )
                RegiCompactBubbleButton(
                    text = "Ubicar y guardar",
                    icon = Icons.Rounded.Check,
                    tone = RegiPastelTone.MINT,
                    isDark = isDark,
                    enabled = address.isNotBlank() && !isSaving,
                    isLoading = isSaving,
                    height = 48.dp,
                    cornerRadius = 18.dp,
                    onClick = { onSave(address.trim(), instructions.trim()) },
                    modifier = Modifier.weight(1.35f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PackageRequirementsSheet(
    requirements: List<RoutePackageRequirementDto>,
    isSaving: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    onDismiss: () -> Unit,
    onConfirm: (Map<Int, Int>) -> Unit
) {
    val counts = remember(requirements) {
        mutableStateMapOf<Int, Int>().apply {
            requirements.forEach { req ->
                put(req.id, (req.totalPackages ?: 1).coerceIn(0, 50))
            }
        }
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { if (!isSaving) onDismiss() },
        sheetState = sheetState,
        containerColor = t.sheetTop,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(
                            Brush.linearGradient(
                                if (isDark) listOf(Color(0xFF564A2E), Color(0xFF423822))
                                else listOf(Color(0xFFFFFBE2), LemonChiffon)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Inventory2,
                        contentDescription = null,
                        tint = t.inkAmber,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Confirma bolsas antes de salir",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = t.ink
                    )
                    Text(
                        text = "${requirements.size} ${if (requirements.size == 1) "pedido necesita" else "pedidos necesitan"} cantidad de bolsas (0 = sin bolsas)",
                        fontFamily = Poppins,
                        fontSize = 12.sp,
                        color = t.inkSecondary
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(requirements, key = { it.id }) { req ->
                    val current = counts[req.id] ?: 1
                    RegiCarvedWell(
                        isDark = isDark,
                        cornerRadius = 16.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = req.clientName,
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = t.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (current == 0) "Pedido #${req.id} · Sin bolsas" else "Pedido #${req.id} · $current bolsa(s)",
                                    fontFamily = Poppins,
                                    fontSize = 11.sp,
                                    color = t.inkSecondary
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StepperOrb(
                                    icon = Icons.Rounded.Remove,
                                    enabled = current > 0 && !isSaving,
                                    isDark = isDark,
                                    t = t,
                                    onClick = { counts[req.id] = (current - 1).coerceAtLeast(0) }
                                )
                                Text(
                                    text = "$current",
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = t.ink
                                )
                                StepperOrb(
                                    icon = Icons.Rounded.Add,
                                    enabled = current < 50 && !isSaving,
                                    isDark = isDark,
                                    t = t,
                                    onClick = { counts[req.id] = (current + 1).coerceAtMost(50) }
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RegiCompactBubbleButton(
                    text = "Cancelar",
                    tone = RegiPastelTone.NEUTRAL,
                    isDark = isDark,
                    enabled = !isSaving,
                    height = 48.dp,
                    cornerRadius = 18.dp,
                    onClick = onDismiss,
                    modifier = Modifier.weight(0.75f)
                )
                RegiCompactBubbleButton(
                    text = "Guardar y crear ruta",
                    icon = Icons.Rounded.Check,
                    tone = RegiPastelTone.MINT,
                    isDark = isDark,
                    enabled = !isSaving,
                    isLoading = isSaving,
                    height = 48.dp,
                    cornerRadius = 18.dp,
                    onClick = { onConfirm(counts.toMap()) },
                    modifier = Modifier.weight(1.35f)
                )
            }
        }
    }
}

@Composable
private fun StepperOrb(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    onClick: () -> Unit
) {
    val view = LocalView.current
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(
                if (enabled) {
                    if (isDark) Color(0xFF423750) else Color.White
                } else {
                    if (isDark) Color(0xFF2B2434) else Color(0xFFF0EAF5)
                }
            )
            .border(1.1.dp, t.wellBorder, CircleShape)
            .clickable(enabled = enabled) {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) t.ink else t.inkMuted,
            modifier = Modifier.size(17.dp)
        )
    }
}
