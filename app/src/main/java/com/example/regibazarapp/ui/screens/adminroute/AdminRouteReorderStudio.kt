package com.example.regibazarapp.ui.screens.adminroute

import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.regibazarapp.data.models.RouteDeliveryDto
import com.example.regibazarapp.ui.components.RegiCarvedWell
import com.example.regibazarapp.ui.components.RegiCompactBubbleButton
import com.example.regibazarapp.ui.components.RegiPastelTile
import com.example.regibazarapp.ui.components.RegiPastelTone
import com.example.regibazarapp.ui.components.RegiTactileFilterPill
import com.example.regibazarapp.ui.components.RegiTactileIconButton
import com.example.regibazarapp.ui.components.RegiTactilePalette
import com.example.regibazarapp.ui.components.RegiTactileSearchBar
import com.example.regibazarapp.ui.components.softColoredShadow
import com.example.regibazarapp.ui.screens.routes.formatShortMoney
import com.example.regibazarapp.ui.theme.BabyPink
import com.example.regibazarapp.ui.theme.FrostedMint
import com.example.regibazarapp.ui.theme.IcyBlue
import com.example.regibazarapp.ui.theme.LemonChiffon
import com.example.regibazarapp.ui.theme.Mauve
import com.example.regibazarapp.ui.theme.Poppins
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class ReorderMoveMode {
    INSERT,
    SWAP
}

private data class ReorderUndoSnapshot(
    val orderedIds: List<Int>,
    val movedIds: Set<Int>
)

/**
 * Estudio interactivo de reordenamiento para rutas pequeñas y grandes (40+ paradas).
 * Combina:
 *  1) Bloques rápidos (1–10, 11–20, 21–30, 31–40…) + buscador por #posición / clienta / colonia
 *  2) Position Jump Sheet (Insertar o Intercambiar 1↔1, atajos Inicio/Siguiente/Final, selector numérico, slider y vista previa de vecinas)
 *  3) Arrastre táctil directo desde la manija ⋮⋮ con auto-scroll y feedback háptico
 *  4) Deshacer paso a paso y guardado atómico en lote (1 sola llamada PUT /reorder)
 */
@Composable
fun AdminRouteReorderStudio(
    deliveries: List<RouteDeliveryDto>,
    isWorking: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    onClose: () -> Unit,
    onAutoOptimize: () -> Unit,
    onSaveOrder: (List<Int>) -> Unit
) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val initialOrder = remember(deliveries) { deliveries.sortedBy { it.sortOrder } }
    val initialPositionById = remember(initialOrder) {
        initialOrder.mapIndexed { idx, d -> d.deliveryId to (idx + 1) }.toMap()
    }
    val byId = remember(initialOrder) { initialOrder.associateBy { it.deliveryId } }

    val draftIds = remember(initialOrder) {
        mutableStateListOf<Int>().apply { addAll(initialOrder.map { it.deliveryId }) }
    }
    val undoStack = remember(initialOrder) { mutableStateListOf<ReorderUndoSnapshot>() }
    var explicitlyMovedIds by remember(initialOrder) { mutableStateOf(setOf<Int>()) }
    var searchQuery by remember { mutableStateOf("") }
    var jumpTargetDeliveryId by remember { mutableStateOf<Int?>(null) }

    // Estado del arrastre táctil directo
    var draggedDeliveryId by remember { mutableStateOf<Int?>(null) }
    var draggedOffsetY by remember { mutableFloatStateOf(0f) }
    var dragStartIds by remember { mutableStateOf<List<Int>?>(null) }
    var dragStartMoved by remember { mutableStateOf<Set<Int>>(emptySet()) }

    val buckets = remember(draftIds.size) { buildReorderRangeBuckets(draftIds.size) }
    val activeBucketStart by remember(buckets) {
        derivedStateOf {
            val firstPos = listState.firstVisibleItemIndex + 1
            buckets.lastOrNull { firstPos >= it.startPosition }?.startPosition ?: 1
        }
    }

    val hasChanges by remember {
        derivedStateOf {
            draftIds.mapIndexed { idx, id -> initialPositionById[id] != idx + 1 }.any { it }
        }
    }
    val pendingOpsCount by remember {
        derivedStateOf { if (hasChanges) maxOf(1, undoStack.size) else 0 }
    }

    // Auto-scroll suave si arrastras cerca del borde superior o inferior
    LaunchedEffect(draggedDeliveryId, draggedOffsetY) {
        val activeId = draggedDeliveryId ?: return@LaunchedEffect
        while (draggedDeliveryId == activeId) {
            val info = listState.layoutInfo
            val item = info.visibleItemsInfo.firstOrNull { it.key == activeId }
            if (item != null) {
                val centerY = item.offset + item.size / 2f + draggedOffsetY
                val topZone = info.viewportStartOffset + 120f
                val bottomZone = info.viewportEndOffset - 160f
                when {
                    centerY < topZone -> listState.scrollBy(-18f)
                    centerY > bottomZone -> listState.scrollBy(18f)
                }
            }
            delay(24)
        }
    }

    fun pushUndo() {
        undoStack.add(
            ReorderUndoSnapshot(
                orderedIds = draftIds.toList(),
                movedIds = explicitlyMovedIds
            )
        )
    }

    fun applyJumpMove(deliveryId: Int, targetPos1Based: Int, mode: ReorderMoveMode) {
        val fromIdx = draftIds.indexOf(deliveryId)
        if (fromIdx < 0) return
        val toIdx = (targetPos1Based - 1).coerceIn(0, draftIds.lastIndex)
        if (fromIdx == toIdx) return

        pushUndo()
        if (mode == ReorderMoveMode.SWAP) {
            val otherId = draftIds[toIdx]
            draftIds[toIdx] = deliveryId
            draftIds[fromIdx] = otherId
            explicitlyMovedIds = explicitlyMovedIds + deliveryId + otherId
        } else {
            draftIds.removeAt(fromIdx)
            draftIds.add(toIdx, deliveryId)
            explicitlyMovedIds = explicitlyMovedIds + deliveryId
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
        } else {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        }

        searchQuery = ""
        scope.launch {
            listState.animateScrollToItem((toIdx - 1).coerceAtLeast(0))
        }
    }

    val normalizedQuery = searchQuery.trim().lowercase().removePrefix("#")
    val visibleEntries: List<Pair<Int, RouteDeliveryDto>> = draftIds.mapIndexedNotNull { idx, id ->
        val d = byId[id] ?: return@mapIndexedNotNull null
        val pos = idx + 1
        val matches = normalizedQuery.isBlank() ||
            pos.toString() == normalizedQuery ||
            d.clientName.lowercase().contains(normalizedQuery) ||
            d.displayAddress.orEmpty().lowercase().contains(normalizedQuery)
        if (matches) idx to d else null
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // ── Header de Reorder Studio ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RegiTactileIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Cerrar reordenamiento",
                    isDark = isDark,
                    onClick = onClose
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Reordenar paradas",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = t.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isDark) Mauve.copy(alpha = 0.24f) else Mauve.copy(alpha = 0.52f))
                                .padding(horizontal = 7.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "${draftIds.size} paradas",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = t.inkPlum
                            )
                        }
                        Text(
                            text = "Toca # o arrastra ⋮⋮",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = t.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                RegiTactileIconButton(
                    icon = Icons.Rounded.AutoFixHigh,
                    contentDescription = "Optimizar automáticamente por GPS",
                    isDark = isDark,
                    onClick = onAutoOptimize
                )
            }

            // ── Buscador rápido + Bloques 1–10 · 11–20 · 21–30 · 31–40 ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RegiTactileSearchBar(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "Busca #27, clienta o colonia…",
                    isDark = isDark
                )

                if (buckets.isNotEmpty() && searchQuery.isBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        buckets.forEach { bucket ->
                            RegiTactileFilterPill(
                                label = bucket.label,
                                selected = activeBucketStart == bucket.startPosition,
                                isDark = isDark,
                                tone = RegiPastelTone.BLUE,
                                onClick = {
                                    scope.launch {
                                        listState.animateScrollToItem(bucket.startPosition - 1)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // ── Lista compacta interactiva ──
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = 116.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(
                    items = visibleEntries,
                    key = { _, (_, delivery) -> delivery.deliveryId }
                ) { _, (actualIndex, delivery) ->
                    val pos = actualIndex + 1
                    val origPos = initialPositionById[delivery.deliveryId] ?: pos
                    val isExplicitlyMoved = delivery.deliveryId in explicitlyMovedIds && origPos != pos
                    val isDragging = draggedDeliveryId == delivery.deliveryId
                    val dragScale by animateFloatAsState(
                        targetValue = if (isDragging) 1.03f else 1f,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
                        label = "reorder-drag-scale"
                    )

                    ReorderCompactRow(
                        delivery = delivery,
                        position = pos,
                        originalPosition = origPos,
                        isExplicitlyMoved = isExplicitlyMoved,
                        isDragging = isDragging,
                        dragEnabled = normalizedQuery.isBlank(),
                        isDark = isDark,
                        t = t,
                        modifier = Modifier
                            .zIndex(if (isDragging) 12f else 0f)
                            .graphicsLayer {
                                scaleX = dragScale
                                scaleY = dragScale
                                translationY = if (isDragging) draggedOffsetY else 0f
                            },
                        onOpenJump = { jumpTargetDeliveryId = delivery.deliveryId },
                        onDragStart = {
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                            dragStartIds = draftIds.toList()
                            dragStartMoved = explicitlyMovedIds
                            draggedDeliveryId = delivery.deliveryId
                            draggedOffsetY = 0f
                        },
                        onDragDelta = { deltaY ->
                            draggedOffsetY += deltaY
                            val currentIdx = draftIds.indexOf(delivery.deliveryId)
                            if (currentIdx < 0) return@ReorderCompactRow

                            val info = listState.layoutInfo.visibleItemsInfo
                            val currentItem = info.firstOrNull { it.key == delivery.deliveryId }
                                ?: return@ReorderCompactRow
                            val currentCenter = currentItem.offset + currentItem.size / 2f + draggedOffsetY

                            val targetItem = info.firstOrNull { candidate ->
                                candidate.key != delivery.deliveryId &&
                                    currentCenter in candidate.offset.toFloat()..(candidate.offset + candidate.size).toFloat()
                            }
                            if (targetItem != null) {
                                val targetIdx = draftIds.indexOf(targetItem.key)
                                if (targetIdx >= 0 && targetIdx != currentIdx) {
                                    val moved = draftIds.removeAt(currentIdx)
                                    draftIds.add(targetIdx, moved)
                                    draggedOffsetY += (currentItem.offset - targetItem.offset)
                                    explicitlyMovedIds = explicitlyMovedIds + delivery.deliveryId
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                }
                            }
                        },
                        onDragEnd = {
                            val before = dragStartIds
                            if (before != null && before != draftIds.toList()) {
                                undoStack.add(
                                    ReorderUndoSnapshot(
                                        orderedIds = before,
                                        movedIds = dragStartMoved
                                    )
                                )
                            }
                            dragStartIds = null
                            draggedDeliveryId = null
                            draggedOffsetY = 0f
                        }
                    )
                }
            }
        }

        // ── Dock inferior fijo: Deshacer + Guardar orden [N] ──
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to t.background.copy(alpha = 0f),
                            0.28f to t.background.copy(alpha = 0.94f),
                            1f to t.background
                        )
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RegiCompactBubbleButton(
                    text = "Deshacer",
                    icon = Icons.AutoMirrored.Rounded.Undo,
                    tone = RegiPastelTone.NEUTRAL,
                    isDark = isDark,
                    enabled = undoStack.isNotEmpty() && !isWorking,
                    height = 50.dp,
                    cornerRadius = 18.dp,
                    onClick = {
                        if (undoStack.isNotEmpty()) {
                            val prev = undoStack.removeAt(undoStack.lastIndex)
                            draftIds.clear()
                            draftIds.addAll(prev.orderedIds)
                            explicitlyMovedIds = prev.movedIds
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        }
                    },
                    modifier = Modifier.width(126.dp)
                )

                RegiCompactBubbleButton(
                    text = "Guardar orden",
                    icon = Icons.Rounded.Check,
                    badgeText = pendingOpsCount.takeIf { it > 0 }?.toString(),
                    tone = RegiPastelTone.MINT,
                    isDark = isDark,
                    enabled = hasChanges && !isWorking,
                    isLoading = isWorking,
                    height = 50.dp,
                    cornerRadius = 19.dp,
                    onClick = { onSaveOrder(draftIds.toList()) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    // ── Position Jump Sheet («Mover parada #27 → #2 en 1 seg») ──
    jumpTargetDeliveryId?.let { targetId ->
        val orderedList = draftIds.mapNotNull { byId[it] }
        val currentIdx = orderedList.indexOfFirst { it.deliveryId == targetId }
        if (currentIdx >= 0) {
            PositionJumpBottomSheet(
                orderedStops = orderedList,
                currentIndex = currentIdx,
                isDark = isDark,
                t = t,
                onDismiss = { jumpTargetDeliveryId = null },
                onConfirm = { newPos1Based, mode ->
                    jumpTargetDeliveryId = null
                    applyJumpMove(targetId, newPos1Based, mode)
                }
            )
        }
    }
}

@Composable
private fun ReorderCompactRow(
    delivery: RouteDeliveryDto,
    position: Int,
    originalPosition: Int,
    isExplicitlyMoved: Boolean,
    isDragging: Boolean,
    dragEnabled: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    modifier: Modifier = Modifier,
    onOpenJump: () -> Unit,
    onDragStart: () -> Unit,
    onDragDelta: (Float) -> Unit,
    onDragEnd: () -> Unit
) {
    val isDelivered = delivery.status.equals("Delivered", ignoreCase = true)
    val rowShape = RoundedCornerShape(19.dp)
    val rowBg = when {
        isDragging && !isDark -> Brush.verticalGradient(listOf(Color.White, Color(0xFFFFFAFE)))
        isDragging -> Brush.verticalGradient(listOf(Color(0xFF423750), Color(0xFF392F45)))
        isExplicitlyMoved && !isDark -> Brush.linearGradient(listOf(Color.White, Color(0xFFF1FDF6), Color(0xFFEEF9FF)))
        isExplicitlyMoved -> Brush.linearGradient(listOf(Color(0xFF2D3E3A), Color(0xFF2D3748)))
        else -> Brush.verticalGradient(listOf(t.cardTop, t.cardBottom))
    }
    val borderColor = when {
        isDragging -> BabyPink.copy(alpha = 0.92f)
        isExplicitlyMoved -> if (isDark) IcyBlue.copy(alpha = 0.55f) else Color(0xCC72C89E)
        else -> t.cardBorder
    }
    val lipColor = when {
        isExplicitlyMoved && !isDark -> Color(0x7068BA90)
        isDragging -> Color(0x70C678E0)
        else -> t.cardLip
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .softColoredShadow(
                color = if (isDragging) Color(0x459A66B6) else t.cardShadow,
                cornerRadius = 19.dp,
                blurRadius = if (isDragging) 24.dp else 12.dp,
                offsetY = if (isDragging) 12.dp else 5.dp
            )
            .clip(rowShape)
            .background(lipColor)
            .padding(bottom = 3.dp)
            .clip(rowShape)
            .background(rowBg)
            .border(if (isDragging || isExplicitlyMoved) 1.6.dp else 1.2.dp, borderColor, rowShape)
            .padding(horizontal = 9.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Botón #27 ▾ tappable para abrir el Position Jump Sheet
            val pillBrush = when {
                isDelivered -> Brush.linearGradient(listOf(Color(0xFFDCF8E8), Color(0xFFB5EBD0)))
                isExplicitlyMoved -> Brush.linearGradient(listOf(Color(0xFFD7F8E6), IcyBlue))
                else -> Brush.linearGradient(listOf(Color(0xFFF3DCFE), Mauve))
            }
            val pillInk = when {
                isDelivered || isExplicitlyMoved -> Color(0xFF1D4434)
                else -> Color(0xFF5B326C)
            }
            val pillLip = when {
                isDelivered || isExplicitlyMoved -> Color(0x7862B090)
                else -> Color(0x7AB284D2)
            }

            Box(
                modifier = Modifier
                    .widthIn(min = 52.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(pillLip)
                    .padding(bottom = 2.5.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(pillBrush)
                    .border(1.1.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(13.dp))
                    .clickable(onClick = onOpenJump)
                    .padding(horizontal = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = "#$position",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = pillInk
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Saltar posición",
                        tint = pillInk,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            // Nombre + badge «antes #27» + monto primero para nunca truncarse
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenJump),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = delivery.clientName,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = t.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isExplicitlyMoved) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .background(if (isDark) FrostedMint.copy(alpha = 0.24f) else FrostedMint.copy(alpha = 0.92f))
                                .padding(horizontal = 6.dp, vertical = 1.5.dp)
                        ) {
                            Text(
                                text = "antes #$originalPosition",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp,
                                color = t.inkMint,
                                maxLines = 1
                            )
                        }
                    }
                }

                val moneyTag = when {
                    delivery.isTandaDelivery -> "Tanda"
                    delivery.balanceDue > 0.01 -> formatShortMoney(delivery.balanceDue)
                    else -> "Pagado"
                }
                Text(
                    text = "$moneyTag · ${stopDisplayAddress(delivery)}",
                    fontFamily = Poppins,
                    fontSize = 11.sp,
                    color = t.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Manija táctil ⋮⋮ para drag-and-drop real
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDragging) Mauve.copy(alpha = 0.45f) else t.wellBg)
                    .let { base ->
                        if (dragEnabled) {
                            base.pointerInput(delivery.deliveryId) {
                                detectDragGestures(
                                    onDragStart = { onDragStart() },
                                    onDragEnd = { onDragEnd() },
                                    onDragCancel = { onDragEnd() },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        onDragDelta(dragAmount.y)
                                    }
                                )
                            }
                        } else {
                            base
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.DragIndicator,
                    contentDescription = "Arrastrar para reordenar",
                    tint = if (isDragging) t.inkPlum else if (dragEnabled) t.inkMuted else t.inkMuted.copy(alpha = 0.35f),
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PositionJumpBottomSheet(
    orderedStops: List<RouteDeliveryDto>,
    currentIndex: Int,
    isDark: Boolean,
    t: RegiTactilePalette,
    onDismiss: () -> Unit,
    onConfirm: (targetPosition1Based: Int, mode: ReorderMoveMode) -> Unit
) {
    val total = orderedStops.size
    val currentPos = currentIndex + 1
    val stop = orderedStops[currentIndex]
    val nextActivePos = remember(orderedStops) { nextActiveStopPosition(orderedStops) }
    val others = remember(orderedStops, currentIndex) {
        orderedStops.filterIndexed { index, _ -> index != currentIndex }
    }

    var moveMode by remember { mutableStateOf(ReorderMoveMode.INSERT) }
    var targetPos by remember { mutableIntStateOf(currentPos) }
    var numericText by remember { mutableStateOf(currentPos.toString()) }

    fun setTarget(newVal: Int) {
        val clamped = newVal.coerceIn(1, total)
        targetPos = clamped
        numericText = clamped.toString()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = t.sheetTop,
        shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Mover parada #$currentPos",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = t.ink
                )
                Text(
                    text = "${stop.clientName} · ${stopDisplayAddress(stop)}",
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    color = t.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Toggle Insertar (recorre) vs Intercambiar 1 ↔ 1
            RegiCarvedWell(
                isDark = isDark,
                cornerRadius = 15.dp,
                contentPadding = PaddingValues(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    JumpModeChip(
                        label = "Insertar (recorre)",
                        selected = moveMode == ReorderMoveMode.INSERT,
                        isDark = isDark,
                        t = t,
                        modifier = Modifier.weight(1f),
                        onClick = { moveMode = ReorderMoveMode.INSERT }
                    )
                    JumpModeChip(
                        label = "Intercambiar 1 ↔ 1",
                        selected = moveMode == ReorderMoveMode.SWAP,
                        isDark = isDark,
                        t = t,
                        modifier = Modifier.weight(1f),
                        onClick = { moveMode = ReorderMoveMode.SWAP }
                    )
                }
            }

            // 3 Atajos 1-toque: Al inicio / Siguiente / Al final
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickJumpTile(
                    title = "⤒ Al inicio",
                    subtitle = "Posición #1",
                    tone = RegiPastelTone.MAUVE,
                    isDark = isDark,
                    modifier = Modifier.weight(1f),
                    onClick = { setTarget(1) }
                )
                QuickJumpTile(
                    title = "★ Siguiente",
                    subtitle = "Posición #$nextActivePos",
                    tone = RegiPastelTone.BLUE,
                    isDark = isDark,
                    modifier = Modifier.weight(1f),
                    onClick = { setTarget(nextActivePos) }
                )
                QuickJumpTile(
                    title = "⤓ Al final",
                    subtitle = "Posición #$total",
                    tone = RegiPastelTone.LEMON,
                    isDark = isDark,
                    modifier = Modifier.weight(1f),
                    onClick = { setTarget(total) }
                )
            }

            // Stepper tallado (− [ 2 ] +) con teclado numérico directo
            RegiCarvedWell(
                isDark = isDark,
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StepCircleButton(
                        symbol = "−",
                        enabled = targetPos > 1,
                        isDark = isDark,
                        t = t,
                        onClick = { setTarget(targetPos - 1) }
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "POSICIÓN DESTINO (1–$total)",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp,
                            color = t.inkSecondary
                        )
                        BasicTextField(
                            value = numericText,
                            onValueChange = { raw ->
                                val digits = raw.filter(Char::isDigit).take(3)
                                numericText = digits
                                digits.toIntOrNull()?.let { parsed ->
                                    targetPos = parsed.coerceIn(1, total)
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            textStyle = TextStyle(
                                color = t.inkPlum,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                textAlign = TextAlign.Center
                            ),
                            cursorBrush = SolidColor(t.inkPlum),
                            modifier = Modifier.width(88.dp)
                        )
                    }
                    StepCircleButton(
                        symbol = "+",
                        enabled = targetPos < total,
                        isDark = isDark,
                        t = t,
                        onClick = { setTarget(targetPos + 1) }
                    )
                }
            }

            // Slider 1..N
            if (total > 1) {
                Slider(
                    value = targetPos.toFloat(),
                    onValueChange = { setTarget(it.roundToInt()) },
                    valueRange = 1f..total.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = if (isDark) Mauve else Color(0xFFB76CE6),
                        activeTrackColor = if (isDark) IcyBlue else Color(0xFFCFA0EE),
                        inactiveTrackColor = t.wellBg
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Vista previa en vivo de vecinas
            RegiCarvedWell(
                isDark = isDark,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(11.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (moveMode == ReorderMoveMode.SWAP) {
                        val other = orderedStops.getOrNull(targetPos - 1)
                        if (other == null || other.deliveryId == stop.deliveryId) {
                            NeighborHighlightRow(
                                num = "#$targetPos",
                                text = "Elige otra posición para intercambiar con ${stop.clientName}",
                                isPrimary = true,
                                isDark = isDark,
                                t = t
                            )
                        } else {
                            NeighborHighlightRow(
                                num = "#$targetPos",
                                text = "↑ ${stop.clientName} pasa a #$targetPos",
                                isPrimary = true,
                                isDark = isDark,
                                t = t
                            )
                            NeighborHighlightRow(
                                num = "#$currentPos",
                                text = "↓ ${other.clientName} pasa a #$currentPos",
                                isPrimary = false,
                                isDark = isDark,
                                t = t
                            )
                            Text(
                                text = "✓ Las otras ${(total - 2).coerceAtLeast(0)} paradas conservan su número",
                                fontFamily = Poppins,
                                fontSize = 11.sp,
                                color = t.inkSecondary
                            )
                        }
                    } else {
                        val insertIdx = (targetPos - 1).coerceIn(0, others.size)
                        val before = if (insertIdx > 0) others[insertIdx - 1] else null
                        val after = if (insertIdx < others.size) others[insertIdx] else null

                        Text(
                            text = if (before != null) {
                                "#${targetPos - 1}   ↑ Antes: ${before.clientName}"
                            } else {
                                "⤒   Quedará como la primera parada de la ruta"
                            },
                            fontFamily = Poppins,
                            fontSize = 11.5.sp,
                            color = t.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        NeighborHighlightRow(
                            num = "#$targetPos",
                            text = "● ${stop.clientName} (aquí)",
                            isPrimary = true,
                            isDark = isDark,
                            t = t
                        )
                        Text(
                            text = if (after != null) {
                                "#${targetPos + 1}   ↓ Después: ${after.clientName}"
                            } else {
                                "⤓   Quedará al final de la ruta"
                            },
                            fontFamily = Poppins,
                            fontSize = 11.5.sp,
                            color = t.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Botón burbuja 3D de confirmación
            val ctaLabel = when {
                targetPos == currentPos -> "Mantener en posición #$targetPos"
                moveMode == ReorderMoveMode.SWAP -> "Intercambiar #$currentPos ↔ #$targetPos"
                else -> "Mover de #$currentPos → #$targetPos"
            }
            RegiCompactBubbleButton(
                text = ctaLabel,
                tone = RegiPastelTone.MINT,
                isDark = isDark,
                height = 52.dp,
                cornerRadius = 19.dp,
                onClick = {
                    if (targetPos == currentPos) onDismiss() else onConfirm(targetPos, moveMode)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun JumpModeChip(
    label: String,
    selected: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(
                if (selected) {
                    if (isDark) Color(0xFF473C56) else Color.White
                } else {
                    Color.Transparent
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            color = if (selected) t.inkPlum else t.inkSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun QuickJumpTile(
    title: String,
    subtitle: String,
    tone: RegiPastelTone,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val ink = when (tone) {
        RegiPastelTone.MAUVE -> if (isDark) Color(0xFFF3E2FF) else Color(0xFF5B326C)
        RegiPastelTone.BLUE -> if (isDark) Color(0xFFDDF4FF) else Color(0xFF23536D)
        else -> if (isDark) Color(0xFFFFF8CC) else Color(0xFF6E5114)
    }
    RegiPastelTile(
        tone = tone,
        isDark = isDark,
        onClick = onClick,
        modifier = modifier,
        cornerRadius = 16.dp,
        lipDepth = 3.dp,
        contentPadding = PaddingValues(vertical = 8.dp, horizontal = 6.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                color = ink,
                maxLines = 1
            )
            Text(
                text = subtitle,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                color = ink.copy(alpha = 0.78f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun StepCircleButton(
    symbol: String,
    enabled: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = Modifier
            .size(44.dp)
            .graphicsLayer { alpha = if (enabled) 1f else 0.42f }
            .clip(shape)
            .background(if (isDark) Color(0xFF211A2B) else Color(0x52B69ACC))
            .padding(bottom = 2.5.dp)
            .clip(shape)
            .background(if (isDark) Color(0xFF423750) else Color.White)
            .border(1.1.dp, if (isDark) Color.White.copy(alpha = 0.14f) else Color.White, shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = t.ink
        )
    }
}

@Composable
private fun NeighborHighlightRow(
    num: String,
    text: String,
    isPrimary: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette
) {
    val bg = if (isPrimary) {
        if (isDark) FrostedMint.copy(alpha = 0.20f) else Color(0xC7D0F4DE)
    } else {
        if (isDark) Mauve.copy(alpha = 0.22f) else Color(0x70E4C1F9)
    }
    val border = if (isPrimary) {
        if (isDark) FrostedMint.copy(alpha = 0.40f) else Color(0x8872C096)
    } else {
        if (isDark) Mauve.copy(alpha = 0.40f) else Color(0x88BE8ED8)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = num,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = t.ink
        )
        Text(
            text = text,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = t.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
