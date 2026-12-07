package com.example.regibazarapp.ui.screens.routebuilder

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.EditLocationAlt
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SyncAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.regibazarapp.data.models.AvailableTandaDto
import com.example.regibazarapp.data.models.OrderSummaryDto
import com.example.regibazarapp.data.models.PreviewRouteResponse
import com.example.regibazarapp.data.models.PreviewStopDto
import com.example.regibazarapp.ui.components.RegiCarvedWell
import com.example.regibazarapp.ui.components.RegiCompactBubbleButton
import com.example.regibazarapp.ui.components.RegiPastelTone
import com.example.regibazarapp.ui.components.RegiScreenAuroraBackdrop
import com.example.regibazarapp.ui.components.RegiTactileCard
import com.example.regibazarapp.ui.components.RegiTactileFilterPill
import com.example.regibazarapp.ui.components.RegiTactileIconButton
import com.example.regibazarapp.ui.components.RegiTactilePalette
import com.example.regibazarapp.ui.components.RegiTactileSearchBar
import com.example.regibazarapp.ui.components.StartRouteFundDialog
import com.example.regibazarapp.ui.components.rememberRegiTactilePalette
import com.example.regibazarapp.ui.theme.BabyPink
import com.example.regibazarapp.ui.theme.FrostedMint
import com.example.regibazarapp.ui.theme.IcyBlue
import com.example.regibazarapp.ui.theme.LemonChiffon
import com.example.regibazarapp.ui.theme.LocalThemeController
import com.example.regibazarapp.ui.theme.Mauve
import com.example.regibazarapp.ui.theme.Poppins
import com.example.regibazarapp.ui.utils.DirectionsManager
import com.example.regibazarapp.ui.utils.MapUtils
import com.example.regibazarapp.ui.utils.filterAvailableTandas
import com.example.regibazarapp.ui.utils.filterRouteOrders
import com.example.regibazarapp.ui.utils.formatRouteDistance
import com.example.regibazarapp.ui.utils.formatRouteDuration
import com.example.regibazarapp.ui.utils.formatRouteMoney
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun RouteBuilderScreen(
    routeId: Int?,
    onBack: () -> Unit,
    onRouteSaved: (Int) -> Unit,
    viewModel: RouteBuilderViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val themeController = LocalThemeController.current
    val isDark = themeController.isDark
    val t = rememberRegiTactilePalette(isDark)
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val todayUtc = remember { LocalDate.now(ZoneOffset.UTC) }

    val selectionSummary = remember(uiState) { routeBuilderSelectionSummary(uiState) }

    var activeQuickFilterName by rememberSaveable { mutableStateOf(RouteBuilderQuickFilter.ALL.name) }
    val activeQuickFilter = RouteBuilderQuickFilter.entries.firstOrNull { it.name == activeQuickFilterName }
        ?: RouteBuilderQuickFilter.ALL

    val searchedOrders = remember(uiState.orders, uiState.searchQuery) {
        filterRouteOrders(uiState.orders, uiState.searchQuery)
    }
    val quickFilterCounts = remember(searchedOrders, uiState.selectedOrderIds, todayUtc) {
        builderQuickFilterCounts(searchedOrders, uiState.selectedOrderIds, todayUtc)
    }
    val visibleOrders = remember(searchedOrders, uiState.selectedOrderIds, activeQuickFilter, todayUtc) {
        filterBuilderOrders(searchedOrders, uiState.selectedOrderIds, activeQuickFilter, todayUtc)
    }
    val visibleTandas = remember(uiState.tandas, uiState.searchQuery) {
        filterAvailableTandas(uiState.tandas, uiState.searchQuery)
    }

    var expandedOrderIds by remember { mutableStateOf(setOf<Int>()) }
    var editingAddressFor by remember { mutableStateOf<OrderSummaryDto?>(null) }
    var editingTandaFor by remember { mutableStateOf<AvailableTandaDto?>(null) }
    var editingBagsFor by remember { mutableStateOf<OrderSummaryDto?>(null) }
    var showCamiSheet by remember { mutableStateOf(false) }
    var showSelectionSheet by remember { mutableStateOf(false) }
    var showStartFundDialog by remember { mutableStateOf(false) }

    val speechIntent = remember {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Dime qué pedidos quieres en la ruta")
        }
    }
    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val command = result.data
            ?.getStringArrayListExtra(SpeechRecognizer.RESULTS_RECOGNITION)
            ?.firstOrNull()
        if (!command.isNullOrBlank()) {
            showCamiSheet = false
            viewModel.applyCamiSelection(command)
        }
    }
    val microphonePermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) speechLauncher.launch(speechIntent)
    }

    BackHandler(enabled = uiState.preview != null) {
        viewModel.closePreview()
    }

    LaunchedEffect(routeId) {
        viewModel.initialize(routeId)
    }

    LaunchedEffect(uiState.error, uiState.message) {
        val feedback = uiState.error ?: uiState.message
        if (!feedback.isNullOrBlank()) {
            snackbarHostState.showSnackbar(feedback)
            viewModel.clearFeedback()
        }
    }

    LaunchedEffect(uiState.savedRouteId) {
        val savedRouteId = uiState.savedRouteId ?: return@LaunchedEffect
        viewModel.consumeSavedRoute()
        onRouteSaved(savedRouteId)
    }

    // ── BottomSheets & Dialogs ──

    editingAddressFor?.let { order ->
        AddressCaptureSheet(
            dialogKey = "order-${order.id}",
            clientName = order.clientName,
            currentAddress = order.effectiveAddress,
            currentInstructions = order.deliveryInstructions,
            isSaving = uiState.isGeocoding,
            isDark = isDark,
            t = t,
            onDismiss = { editingAddressFor = null },
            onSave = { address, instructions ->
                viewModel.saveAddress(order.id, address, instructions)
                editingAddressFor = null
            }
        )
    }

    editingTandaFor?.let { tanda ->
        AddressCaptureSheet(
            dialogKey = "tanda-${tanda.tandaParticipantId}",
            clientName = tanda.clientName,
            currentAddress = tanda.clientAddress,
            currentInstructions = tanda.deliveryInstructions,
            isSaving = uiState.isGeocoding,
            isDark = isDark,
            t = t,
            onDismiss = { editingTandaFor = null },
            onSave = { address, instructions ->
                viewModel.saveTandaAddress(tanda.tandaParticipantId, address, instructions)
                editingTandaFor = null
            }
        )
    }

    editingBagsFor?.let { order ->
        val freshOrder = uiState.orders.firstOrNull { it.id == order.id } ?: order
        QuickBagCountSheet(
            order = freshOrder,
            isSaving = uiState.updatingBagOrderId == freshOrder.id,
            isDark = isDark,
            t = t,
            onDismiss = { editingBagsFor = null },
            onSave = { count ->
                viewModel.updateOrderBags(freshOrder.id, count)
                editingBagsFor = null
            }
        )
    }

    if (showCamiSheet) {
        CamiBuilderSheet(
            initialCommand = uiState.aiCommand,
            isProcessing = uiState.isApplyingAi,
            isDark = isDark,
            t = t,
            onDismiss = { showCamiSheet = false },
            onListen = {
                if (
                    ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                    PackageManager.PERMISSION_GRANTED
                ) {
                    speechLauncher.launch(speechIntent)
                } else {
                    microphonePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            },
            onApply = { command ->
                showCamiSheet = false
                viewModel.applyCamiSelection(command)
            }
        )
    }

    if (showSelectionSheet) {
        val selectedOrders = remember(uiState.orders, uiState.selectedOrderIds) {
            uiState.orders.filter { it.id in uiState.selectedOrderIds }
        }
        val selectedTandas = remember(uiState.tandas, uiState.selectedTandaIds) {
            uiState.tandas.filter { it.tandaParticipantId in uiState.selectedTandaIds }
        }
        SelectionReviewSheet(
            selectedOrders = selectedOrders,
            selectedTandas = selectedTandas,
            summary = selectionSummary,
            isDark = isDark,
            t = t,
            onDismiss = { showSelectionSheet = false },
            onRemoveOrder = viewModel::toggleOrder,
            onRemoveTanda = viewModel::toggleTanda,
            onClearAll = viewModel::clearSelection,
            onOpenPreview = viewModel::previewRoute
        )
    }

    // FIX: cancelar el diálogo de caja chica solo cierra el diálogo (NO crea la ruta por accidente).
    if (showStartFundDialog) {
        StartRouteFundDialog(
            initialExchangeRate = 18.0,
            onDismiss = { showStartFundDialog = false },
            onConfirmStart = { req ->
                showStartFundDialog = false
                viewModel.saveRoute(req)
            }
        )
    }

    // FIX: confirmar bolsas ya dispara saveRoute(pendingFundRequest) internamente; no reabrir caja chica.
    if (uiState.packageRequirements.isNotEmpty()) {
        PackageRequirementsSheet(
            requirements = uiState.packageRequirements,
            isSaving = uiState.isSavingPackages,
            isDark = isDark,
            t = t,
            onDismiss = viewModel::dismissPackageRequirements,
            onConfirm = { counts ->
                viewModel.confirmPackageRequirements(counts)
            }
        )
    }

    fun triggerSaveAction() {
        if (uiState.selectedCount == 0 || uiState.isSaving) return
        if (routeId == null) {
            showStartFundDialog = true
        } else {
            viewModel.saveRoute(null)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Fondo pastel aurora edge-to-edge
        RegiScreenAuroraBackdrop(isDark = isDark)

        // 2. Estructura principal
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            BuilderTopHeader(
                routeId = routeId,
                isPreviewMode = uiState.preview != null,
                availableCount = uiState.orders.size + uiState.tandas.size,
                selectedCount = selectionSummary.selectedStops,
                preview = uiState.preview,
                isApplyingAi = uiState.isApplyingAi,
                isDark = isDark,
                t = t,
                onBack = {
                    if (uiState.preview != null) viewModel.closePreview() else onBack()
                },
                onOpenCami = { showCamiSheet = true }
            )

            if (uiState.isPreviewing || uiState.isSaving || uiState.isGeocoding || uiState.isApplyingAi) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(3.dp)
                        .clip(CircleShape),
                    color = if (isDark) Mauve else Color(0xFFB569D6),
                    trackColor = t.wellBg
                )
            }

            if (uiState.isLoading) {
                BuilderLoadingSkeleton(isDark = isDark)
            } else {
                AnimatedContent(
                    targetState = uiState.preview,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "route-builder-mode",
                    modifier = Modifier.weight(1f)
                ) { preview ->
                    if (preview != null) {
                        RoutePreviewTactileContent(
                            preview = preview,
                            routeId = routeId,
                            routeName = uiState.routeName,
                            useRoadOptimizer = uiState.useRoadOptimizer,
                            isPreviewing = uiState.isPreviewing,
                            isDark = isDark,
                            t = t,
                            onRouteNameChange = viewModel::updateRouteName,
                            onToggleRoadOptimizer = viewModel::toggleRoadOptimizer
                        )
                    } else {
                        SelectionWorkspaceContent(
                            uiState = uiState,
                            selectionSummary = selectionSummary,
                            visibleOrders = visibleOrders,
                            visibleTandas = visibleTandas,
                            activeQuickFilter = activeQuickFilter,
                            quickFilterCounts = quickFilterCounts,
                            expandedOrderIds = expandedOrderIds,
                            todayUtc = todayUtc,
                            isDark = isDark,
                            t = t,
                            onSwitchTab = viewModel::showTandas,
                            onSearchChange = viewModel::updateSearch,
                            onSelectFilter = { activeQuickFilterName = it.name },
                            onSelectVisibleOrders = {
                                viewModel.addVisibleOrdersWithCoordinates(visibleOrders.map { it.id }.toSet())
                            },
                            onClearSelection = viewModel::clearSelection,
                            onBulkGeocode = viewModel::bulkGeocodeSelected,
                            onToggleOrder = viewModel::toggleOrder,
                            onToggleExpandOrder = { id ->
                                expandedOrderIds = if (id in expandedOrderIds) expandedOrderIds - id else expandedOrderIds + id
                            },
                            onEditOrderBags = { editingBagsFor = it },
                            onEditOrderAddress = { editingAddressFor = it },
                            onToggleTanda = viewModel::toggleTanda,
                            onEditTandaAddress = { editingTandaFor = it }
                        )
                    }
                }
            }
        }

        // 3. Snackbar encima del dock inferior
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 114.dp, start = 16.dp, end = 16.dp)
        )

        // 4. Dock táctil 3D inferior
        if (!uiState.isLoading) {
            BuilderBottomDock(
                routeId = routeId,
                summary = selectionSummary,
                isPreviewMode = uiState.preview != null,
                isPreviewing = uiState.isPreviewing,
                isSaving = uiState.isSaving,
                isDark = isDark,
                t = t,
                onOpenSelectionReview = { showSelectionSheet = true },
                onPreviewClick = viewModel::previewRoute,
                onBackToEdit = viewModel::closePreview,
                onSaveClick = ::triggerSaveAction,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun BuilderTopHeader(
    routeId: Int?,
    isPreviewMode: Boolean,
    availableCount: Int,
    selectedCount: Int,
    preview: PreviewRouteResponse?,
    isApplyingAi: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    onBack: () -> Unit,
    onOpenCami: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        RegiTactileIconButton(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = if (isPreviewMode) "Volver a selección" else "Volver a rutas",
            isDark = isDark,
            onClick = onBack
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = when {
                    isPreviewMode -> "Preview optimizado"
                    routeId != null -> "Editar ruta #$routeId"
                    else -> "Armar nueva ruta"
                },
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = t.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = when {
                    preview != null -> "${preview.stops.size} paradas · ${formatRouteDistance(preview.totalDistanceMeters)} · ${formatRouteDuration(preview.totalDurationSeconds)}"
                    selectedCount > 0 -> "$availableCount disponibles · $selectedCount elegidos"
                    else -> "$availableCount disponibles para ruta"
                },
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 11.5.sp,
                color = t.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (!isPreviewMode) {
            CamiHeaderPill(
                isLoading = isApplyingAi,
                isDark = isDark,
                t = t,
                onClick = onOpenCami
            )
        }
    }
}

@Composable
private fun CamiHeaderPill(
    isLoading: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    onClick: () -> Unit
) {
    val view = LocalView.current
    val shape = RoundedCornerShape(15.dp)
    val lip = if (isDark) Color(0xFF241830) else Color(0x80B286D4)
    val bgBrush = if (isDark) {
        Brush.linearGradient(listOf(Color(0xFF563E6D), Color(0xFF3E2D52)))
    } else {
        Brush.linearGradient(listOf(Color(0xFFF6E7FF), Mauve))
    }

    Box(
        modifier = Modifier
            .height(40.dp)
            .clip(shape)
            .background(lip)
            .padding(bottom = 3.dp)
            .clip(shape)
            .background(bgBrush)
            .border(1.2.dp, Color.White.copy(alpha = if (isDark) 0.16f else 0.92f), shape)
            .clickable(enabled = !isLoading) {
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                onClick()
            }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    color = t.inkPlum,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "C.A.M.I.",
                    tint = t.inkPlum,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = "C.A.M.I.",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = t.inkPlum
            )
        }
    }
}

@Composable
private fun SelectionWorkspaceContent(
    uiState: RouteBuilderUiState,
    selectionSummary: RouteBuilderSelectionSummary,
    visibleOrders: List<OrderSummaryDto>,
    visibleTandas: List<AvailableTandaDto>,
    activeQuickFilter: RouteBuilderQuickFilter,
    quickFilterCounts: Map<RouteBuilderQuickFilter, Int>,
    expandedOrderIds: Set<Int>,
    todayUtc: LocalDate,
    isDark: Boolean,
    t: RegiTactilePalette,
    onSwitchTab: (Boolean) -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectFilter: (RouteBuilderQuickFilter) -> Unit,
    onSelectVisibleOrders: () -> Unit,
    onClearSelection: () -> Unit,
    onBulkGeocode: () -> Unit,
    onToggleOrder: (Int) -> Unit,
    onToggleExpandOrder: (Int) -> Unit,
    onEditOrderBags: (OrderSummaryDto) -> Unit,
    onEditOrderAddress: (OrderSummaryDto) -> Unit,
    onToggleTanda: (String) -> Unit,
    onEditTandaAddress: (AvailableTandaDto) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Segmented Control tallado: Pedidos / Tandas
        item(key = "segmented-tabs") {
            BuilderSegmentedControl(
                showTandas = uiState.showTandas,
                ordersCount = uiState.orders.size,
                tandasCount = uiState.tandas.size,
                isDark = isDark,
                t = t,
                onSwitch = onSwitchTab
            )
        }

        // 2. Buscador tallado Soft Neumorphism
        item(key = "search-well") {
            RegiTactileSearchBar(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                placeholder = if (uiState.showTandas) {
                    "Buscar participante, tanda o dirección..."
                } else {
                    "Buscar clienta, #pedido, colonia o producto..."
                },
                isDark = isDark
            )
        }

        // 3. Tira de filtros rápidos en una sola fila (solo Pedidos)
        if (!uiState.showTandas) {
            item(key = "quick-filters") {
                val filterRowItems = buildList {
                    add(RouteBuilderQuickFilter.ALL)
                    if ((quickFilterCounts[RouteBuilderQuickFilter.SELECTED] ?: 0) > 0) {
                        add(RouteBuilderQuickFilter.SELECTED)
                    }
                    if ((quickFilterCounts[RouteBuilderQuickFilter.FAILED_RETRY] ?: 0) > 0) {
                        add(RouteBuilderQuickFilter.FAILED_RETRY)
                    }
                    if ((quickFilterCounts[RouteBuilderQuickFilter.MISSING_BAGS] ?: 0) > 0) {
                        add(RouteBuilderQuickFilter.MISSING_BAGS)
                    }
                    if ((quickFilterCounts[RouteBuilderQuickFilter.MISSING_GPS] ?: 0) > 0) {
                        add(RouteBuilderQuickFilter.MISSING_GPS)
                    }
                    add(RouteBuilderQuickFilter.UP_TO_15_DAYS)
                    add(RouteBuilderQuickFilter.FROM_16_TO_30_DAYS)
                    add(RouteBuilderQuickFilter.MORE_THAN_30_DAYS)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    filterRowItems.forEach { filter ->
                        val count = quickFilterCounts[filter] ?: 0
                        val tone = when (filter) {
                            RouteBuilderQuickFilter.SELECTED -> RegiPastelTone.MINT
                            RouteBuilderQuickFilter.FAILED_RETRY -> RegiPastelTone.PINK
                            RouteBuilderQuickFilter.MISSING_BAGS -> RegiPastelTone.LEMON
                            RouteBuilderQuickFilter.MISSING_GPS -> RegiPastelTone.PINK
                            RouteBuilderQuickFilter.ALL -> RegiPastelTone.BLUE
                            else -> RegiPastelTone.MAUVE
                        }
                        val label = when (filter) {
                            RouteBuilderQuickFilter.FAILED_RETRY -> "Reintentos ($count)"
                            else -> "${filter.label} ($count)"
                        }
                        RegiTactileFilterPill(
                            label = label,
                            selected = activeQuickFilter == filter,
                            isDark = isDark,
                            tone = tone,
                            onClick = { onSelectFilter(filter) }
                        )
                    }
                }
            }
        }

        // 4. Banner GPS inteligente (solo si hay seleccionados sin coordenadas)
        if (selectionSummary.missingCoordinates > 0) {
            item(key = "gps-warning-banner") {
                SmartGpsWarningBanner(
                    missingCount = selectionSummary.missingCoordinates,
                    isGeocoding = uiState.isGeocoding,
                    isDark = isDark,
                    t = t,
                    onAutoGeocode = onBulkGeocode
                )
            }
        }

        // 5. Cabecera de lista + acciones rápidas
        item(key = "list-toolbar") {
            val showingCount = if (uiState.showTandas) visibleTandas.size else visibleOrders.size
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (uiState.showTandas) {
                        "$showingCount TANDAS LISTAS"
                    } else {
                        "$showingCount PEDIDOS DISPONIBLES"
                    },
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 0.6.sp,
                    color = t.inkMuted
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!uiState.showTandas && visibleOrders.any { it.hasCoordinates && it.id !in uiState.selectedOrderIds }) {
                        Text(
                            text = "Elegir visibles",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = t.inkPlum,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onSelectVisibleOrders)
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                    if (uiState.selectedCount > 0) {
                        Text(
                            text = "Limpiar",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = t.inkRose,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onClearSelection)
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        // 6. Tarjetas candidatas
        if (uiState.showTandas) {
            if (visibleTandas.isEmpty()) {
                item(key = "empty-tandas") {
                    BuilderEmptyStateCard(
                        title = "No hay tandas disponibles",
                        subtitle = if (uiState.searchQuery.isNotBlank()) {
                            "Prueba buscando otro nombre o limpia el filtro."
                        } else {
                            "Todas las tandas activas ya están entregadas o en ruta."
                        },
                        isDark = isDark,
                        t = t
                    )
                }
            } else {
                items(visibleTandas, key = { "tanda-${it.tandaParticipantId}" }) { tanda ->
                    TandaCandidateTactileCard(
                        tanda = tanda,
                        selected = tanda.tandaParticipantId in uiState.selectedTandaIds,
                        isDark = isDark,
                        t = t,
                        onToggle = { onToggleTanda(tanda.tandaParticipantId) },
                        onEditAddress = { onEditTandaAddress(tanda) }
                    )
                }
            }
        } else {
            if (visibleOrders.isEmpty()) {
                item(key = "empty-orders") {
                    BuilderEmptyStateCard(
                        title = "Sin pedidos en esta vista",
                        subtitle = if (activeQuickFilter != RouteBuilderQuickFilter.ALL || uiState.searchQuery.isNotBlank()) {
                            "Cambia de filtro rápido o limpia tu búsqueda."
                        } else {
                            "No hay pedidos pendientes listos para enviar a domicilio."
                        },
                        isDark = isDark,
                        t = t,
                        actionLabel = if (activeQuickFilter != RouteBuilderQuickFilter.ALL) "Ver todos" else null,
                        onAction = { onSelectFilter(RouteBuilderQuickFilter.ALL) }
                    )
                }
            } else {
                items(visibleOrders, key = { "order-${it.id}" }) { order ->
                    OrderCandidateTactileCard(
                        order = order,
                        selected = order.id in uiState.selectedOrderIds,
                        isExpanded = order.id in expandedOrderIds,
                        isUpdatingBags = uiState.updatingBagOrderId == order.id,
                        todayUtc = todayUtc,
                        isDark = isDark,
                        t = t,
                        onToggle = { onToggleOrder(order.id) },
                        onToggleExpand = { onToggleExpandOrder(order.id) },
                        onEditBags = { onEditOrderBags(order) },
                        onEditAddress = { onEditOrderAddress(order) }
                    )
                }
            }
        }
    }
}

@Composable
private fun BuilderSegmentedControl(
    showTandas: Boolean,
    ordersCount: Int,
    tandasCount: Int,
    isDark: Boolean,
    t: RegiTactilePalette,
    onSwitch: (Boolean) -> Unit
) {
    val view = LocalView.current
    RegiCarvedWell(
        isDark = isDark,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(4.dp),
        modifier = Modifier.height(48.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val halfWidth = maxWidth / 2
            val thumbOffset by animateDpAsState(
                targetValue = if (showTandas) halfWidth else 0.dp,
                animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
                label = "seg-thumb-offset"
            )
            val thumbShape = RoundedCornerShape(14.dp)

            // Thumb táctil deslizante
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .width(halfWidth)
                    .fillMaxHeight()
                    .clip(thumbShape)
                    .background(if (isDark) Color(0xFF1A1422) else Color(0x4CB69ACC))
                    .padding(bottom = 2.dp)
                    .clip(thumbShape)
                    .background(
                        Brush.verticalGradient(
                            if (isDark) listOf(Color(0xFF473B57), Color(0xFF392F47))
                            else listOf(Color.White, Color(0xFFFAF5FE))
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = if (isDark) 0.14f else 0.95f), thumbShape)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                SegmentTabItem(
                    label = "Pedidos",
                    count = ordersCount,
                    selected = !showTandas,
                    isDark = isDark,
                    t = t,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        onSwitch(false)
                    }
                )
                SegmentTabItem(
                    label = "Tandas",
                    count = tandasCount,
                    selected = showTandas,
                    isDark = isDark,
                    t = t,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        onSwitch(true)
                    }
                )
            }
        }
    }
}

@Composable
private fun SegmentTabItem(
    label: String,
    count: Int,
    selected: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val textColor by animateColorAsState(
        targetValue = if (selected) t.ink else t.inkSecondary,
        animationSpec = tween(160),
        label = "seg-txt"
    )
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                fontFamily = Poppins,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 13.sp,
                color = textColor
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (selected) {
                            if (isDark) Mauve.copy(alpha = 0.24f) else Mauve.copy(alpha = 0.45f)
                        } else {
                            t.inkSecondary.copy(alpha = 0.12f)
                        }
                    )
                    .padding(horizontal = 7.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "$count",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    color = if (selected) t.inkPlum else t.inkSecondary
                )
            }
        }
    }
}

@Composable
private fun SmartGpsWarningBanner(
    missingCount: Int,
    isGeocoding: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    onAutoGeocode: () -> Unit
) {
    RegiCarvedWell(
        isDark = isDark,
        cornerRadius = 18.dp,
        backgroundColor = if (isDark) Color(0xFF42313F) else Color(0xFFFFF2F7),
        borderColor = BabyPink.copy(alpha = if (isDark) 0.36f else 0.72f),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(BabyPink.copy(alpha = if (isDark) 0.22f else 0.38f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOff,
                    contentDescription = null,
                    tint = t.inkRose,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$missingCount ${if (missingCount == 1) "elegido sin GPS" else "elegidos sin GPS"}",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = t.inkRose
                )
                Text(
                    text = "Ubícalos para optimizar mejor la ruta",
                    fontFamily = Poppins,
                    fontSize = 11.sp,
                    color = t.inkSecondary
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isDark) Color(0xFF5D364B) else Color(0xFFFFD6E9)
                    )
                    .border(1.dp, BabyPink.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .clickable(enabled = !isGeocoding, onClick = onAutoGeocode)
                    .padding(horizontal = 11.dp, vertical = 7.dp)
            ) {
                Text(
                    text = if (isGeocoding) "Ubicando..." else "Auto-ubicar",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    color = t.inkRose
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OrderCandidateTactileCard(
    order: OrderSummaryDto,
    selected: Boolean,
    isExpanded: Boolean,
    isUpdatingBags: Boolean,
    todayUtc: LocalDate,
    isDark: Boolean,
    t: RegiTactilePalette,
    onToggle: () -> Unit,
    onToggleExpand: () -> Unit,
    onEditBags: () -> Unit,
    onEditAddress: () -> Unit
) {
    val view = LocalView.current
    val payment = remember(order) { orderCandidatePaymentInfo(order) }
    val shortAge = remember(order, todayUtc) { orderShortAgeTag(order, todayUtc) }
    val needsDateReview = remember(order, todayUtc) { orderNeedsDateReview(order, todayUtc) }

    val cardAccentBorder = when {
        selected -> if (isDark) FrostedMint.copy(alpha = 0.55f) else Color(0xFF72C69B)
        order.isFailedRetry -> BabyPink.copy(alpha = if (isDark) 0.42f else 0.72f)
        else -> null
    }
    val cardAccentLip = when {
        selected -> if (isDark) Color(0xFF284B3B) else Color(0xFF8CD5B0)
        order.isFailedRetry -> if (isDark) Color(0xFF3E2231) else Color(0x66D47EA8)
        else -> null
    }
    val cardBrush = if (selected) {
        Brush.verticalGradient(
            if (isDark) listOf(Color(0xFF31443D), Color(0xFF2A3934))
            else listOf(Color(0xFFF6FFF9), Color(0xFFEBFAF1))
        )
    } else null

    RegiTactileCard(
        isDark = isDark,
        cornerRadius = 22.dp,
        lipDepth = if (selected) 4.dp else 3.5.dp,
        accentBorder = cardAccentBorder,
        accentLip = cardAccentLip,
        backgroundBrush = cardBrush,
        contentPadding = PaddingValues(13.dp),
        onClick = {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            onToggle()
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                BouncyCheckOrb(selected = selected, isDark = isDark, t = t)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Fila 1: Nombre + #id + pill de cobro
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = order.clientName,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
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
                        Spacer(Modifier.weight(0.01f))
                        PaymentMiniPill(payment = payment, isDark = isDark, t = t)
                    }

                    // Banner de reintento si tuvo intento fallido previo
                    if (order.isFailedRetry) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(BabyPink.copy(alpha = if (isDark) 0.20f else 0.32f))
                                .border(0.8.dp, BabyPink.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = null,
                                tint = t.inkRose,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = buildString {
                                    append("Reintento")
                                    if (order.failedAttemptsCount > 1) append(" ×${order.failedAttemptsCount}")
                                    val reason = order.lastFailureReason?.trim()
                                    if (!reason.isNullOrBlank()) append(" · $reason")
                                },
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                color = t.inkRose,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Dirección + botón inline para capturar/editar ubicación
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (order.hasCoordinates) Icons.Rounded.LocationOn else Icons.Rounded.LocationOff,
                            contentDescription = null,
                            tint = if (order.hasCoordinates) t.inkMuted else t.inkRose,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = order.effectiveAddress ?: "Sin dirección · Toca 📍 para ubicar",
                            fontFamily = Poppins,
                            fontWeight = if (order.effectiveAddress == null) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 12.sp,
                            color = if (order.effectiveAddress == null) t.inkRose else t.inkSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    if (!order.hasCoordinates) {
                                        BabyPink.copy(alpha = if (isDark) 0.24f else 0.36f)
                                    } else {
                                        if (isDark) Color(0xFF3E354A) else Color(0xFFF3EDF9)
                                    }
                                )
                                .clickable(onClick = onEditAddress),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EditLocationAlt,
                                contentDescription = "Editar ubicación",
                                tint = if (!order.hasCoordinates) t.inkRose else t.inkSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Fila de meta-chips interactivos: Bolsas (1-tap) · Rayos-X (1-tap) · Antigüedad · Sin GPS
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Chip interactivo de bolsas
                val bagsConfirmed = order.packagesConfirmed
                val bagsLabel = when {
                    isUpdatingBags -> "Guardando..."
                    !bagsConfirmed -> "Falta bolsa"
                    (order.totalPackages ?: 0) == 0 -> "Sin bolsas"
                    else -> "${order.totalPackages} ${if (order.totalPackages == 1) "bolsa" else "bolsas"}"
                }
                InteractiveMetaPill(
                    icon = Icons.Rounded.ShoppingBag,
                    label = bagsLabel,
                    fg = if (bagsConfirmed) t.inkMint else t.inkAmber,
                    bg = if (bagsConfirmed) {
                        if (isDark) Color(0xFF284739) else Color(0xFFE0F7EA)
                    } else {
                        if (isDark) Color(0xFF4C4126) else LemonChiffon
                    },
                    border = if (bagsConfirmed) {
                        FrostedMint.copy(alpha = if (isDark) 0.32f else 0.9f)
                    } else {
                        Color(0x88CCB260)
                    },
                    onClick = onEditBags
                )

                // Chip interactivo de Rayos-X (artículos)
                val itemsCount = if (order.items.isNotEmpty()) order.items.sumOf { it.quantity.coerceAtLeast(1) } else order.itemsCount
                InteractiveMetaPill(
                    icon = Icons.Rounded.Inventory2,
                    label = if (itemsCount > 0) "$itemsCount arts" else "Detalle",
                    trailingIcon = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    fg = if (isExpanded) t.inkPlum else t.inkSecondary,
                    bg = if (isExpanded) {
                        if (isDark) Color(0xFF47365B) else Color(0xFFF3E2FF)
                    } else {
                        if (isDark) Color(0xFF362E41) else Color(0xFFF4EFFA)
                    },
                    border = if (isExpanded) Mauve.copy(alpha = 0.5f) else t.wellBorder,
                    onClick = onToggleExpand
                )

                // Chip compacto de fecha
                InteractiveMetaPill(
                    icon = null,
                    label = shortAge,
                    fg = if (needsDateReview) t.inkAmber else t.inkBlue,
                    bg = if (needsDateReview) {
                        if (isDark) Color(0xFF4B4026) else LemonChiffon.copy(alpha = 0.78f)
                    } else {
                        if (isDark) Color(0xFF2D4154) else Color(0xFFE6F6FE)
                    },
                    border = if (needsDateReview) Color(0x70CCB260) else IcyBlue.copy(alpha = if (isDark) 0.25f else 0.75f),
                    onClick = null
                )

                if (!order.hasCoordinates) {
                    InteractiveMetaPill(
                        icon = Icons.Rounded.LocationOff,
                        label = "Sin GPS",
                        fg = t.inkRose,
                        bg = BabyPink.copy(alpha = if (isDark) 0.22f else 0.34f),
                        border = BabyPink.copy(alpha = 0.55f),
                        onClick = onEditAddress
                    )
                }
            }

            // Panel Rayos-X desplegable (artículos, indicaciones, teléfono)
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(120))
            ) {
                RegiCarvedWell(
                    isDark = isDark,
                    cornerRadius = 15.dp,
                    contentPadding = PaddingValues(11.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (order.items.isNotEmpty()) {
                            order.items.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${item.quantity}×",
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        color = t.inkPlum
                                    )
                                    Text(
                                        text = item.productName,
                                        fontFamily = Poppins,
                                        fontSize = 12.sp,
                                        color = t.ink,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = formatRouteMoney(item.lineTotal),
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.5.sp,
                                        color = t.inkSecondary
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = orderProductSummary(order),
                                fontFamily = Poppins,
                                fontSize = 12.sp,
                                color = t.inkSecondary
                            )
                        }

                        if (!order.deliveryInstructions.isNullOrBlank()) {
                            Text(
                                text = "Nota: ${order.deliveryInstructions}",
                                fontFamily = Poppins,
                                fontSize = 11.sp,
                                color = t.inkPlum
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = orderCreationLabel(order, todayUtc),
                                fontFamily = Poppins,
                                fontSize = 10.5.sp,
                                color = t.inkMuted
                            )
                            if (!order.clientPhone.isNullOrBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Phone,
                                        contentDescription = null,
                                        tint = t.inkBlue,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = order.clientPhone,
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        color = t.inkBlue
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TandaCandidateTactileCard(
    tanda: AvailableTandaDto,
    selected: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    onToggle: () -> Unit,
    onEditAddress: () -> Unit
) {
    val view = LocalView.current
    val cardAccentBorder = if (selected) {
        if (isDark) Mauve.copy(alpha = 0.6f) else Color(0xFFB286D4)
    } else null
    val cardAccentLip = if (selected) {
        if (isDark) Color(0xFF3E2D52) else Color(0x99B286D4)
    } else null
    val cardBrush = if (selected) {
        Brush.verticalGradient(
            if (isDark) listOf(Color(0xFF423254), Color(0xFF352845))
            else listOf(Color(0xFFFCF5FF), Color(0xFFF3E4FE))
        )
    } else null

    RegiTactileCard(
        isDark = isDark,
        cornerRadius = 22.dp,
        lipDepth = if (selected) 4.dp else 3.5.dp,
        accentBorder = cardAccentBorder,
        accentLip = cardAccentLip,
        backgroundBrush = cardBrush,
        contentPadding = PaddingValues(13.dp),
        onClick = {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
            onToggle()
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                BouncyCheckOrb(selected = selected, isDark = isDark, t = t, useMauve = true)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = tanda.clientName,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = t.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        InteractiveMetaPill(
                            icon = Icons.Rounded.AutoAwesome,
                            label = "Sem ${tanda.week}/${tanda.totalWeeks}",
                            fg = t.inkPlum,
                            bg = if (isDark) Color(0xFF4D3863) else Color(0xFFF3E2FF),
                            border = Mauve.copy(alpha = 0.55f),
                            onClick = null
                        )
                    }

                    Text(
                        text = "${tanda.tandaName} · ${tandaProductSummary(tanda)}",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = t.inkPlum,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (tanda.hasCoordinates) Icons.Rounded.LocationOn else Icons.Rounded.LocationOff,
                            contentDescription = null,
                            tint = if (tanda.hasCoordinates) t.inkMuted else t.inkRose,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = tanda.clientAddress ?: "Sin dirección · Toca 📍 para ubicar",
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                            color = if (tanda.clientAddress == null) t.inkRose else t.inkSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    if (!tanda.hasCoordinates) BabyPink.copy(alpha = if (isDark) 0.24f else 0.36f)
                                    else if (isDark) Color(0xFF3E354A) else Color(0xFFF3EDF9)
                                )
                                .clickable(onClick = onEditAddress),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EditLocationAlt,
                                contentDescription = "Editar ubicación",
                                tint = if (!tanda.hasCoordinates) t.inkRose else t.inkSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BouncyCheckOrb(
    selected: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    useMauve: Boolean = false
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.04f else 0.96f,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMedium),
        label = "orb-scale"
    )
    val bg by animateColorAsState(
        targetValue = when {
            selected && useMauve -> if (isDark) Color(0xFF7B56A1) else Mauve
            selected -> if (isDark) Color(0xFF5DC794) else FrostedMint
            isDark -> Color(0xFF282130)
            else -> Color(0xFFF2ECF8)
        },
        animationSpec = tween(160),
        label = "orb-bg"
    )
    val borderColor = when {
        selected && useMauve -> if (isDark) Mauve else Color(0xFF9F6CC4)
        selected -> if (isDark) FrostedMint else Color(0xFF5FB98C)
        else -> t.wellBorder
    }

    Box(
        modifier = Modifier
            .padding(top = 2.dp)
            .size(30.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(bg)
            .border(1.5.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Seleccionado",
                tint = if (useMauve) (if (isDark) Color.White else Color(0xFF4C2560)) else Color(0xFF173D2D),
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
private fun PaymentMiniPill(
    payment: RouteBuilderPaymentInfo,
    isDark: Boolean,
    t: RegiTactilePalette
) {
    val (bg, fg) = when (payment.tone) {
        RouteBuilderPaymentTone.MONEY -> (if (isDark) Color(0xFF4E4327) else LemonChiffon) to t.inkAmber
        RouteBuilderPaymentTone.TRANSFER -> (if (isDark) Color(0xFF2D4458) else IcyBlue.copy(alpha = 0.55f)) to t.inkBlue
        RouteBuilderPaymentTone.SETTLED -> (if (isDark) Color(0xFF264738) else FrostedMint.copy(alpha = 0.72f)) to t.inkMint
        RouteBuilderPaymentTone.TANDA -> (if (isDark) Color(0xFF49355D) else Mauve.copy(alpha = 0.55f)) to t.inkPlum
    }
    val compactText = when (payment.tone) {
        RouteBuilderPaymentTone.MONEY -> formatRouteMoney(payment.amount)
        RouteBuilderPaymentTone.TRANSFER -> "Transf."
        RouteBuilderPaymentTone.SETTLED -> "Pagado"
        RouteBuilderPaymentTone.TANDA -> "Tanda"
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        if (payment.tone == RouteBuilderPaymentTone.TRANSFER) {
            Icon(
                imageVector = Icons.Rounded.SyncAlt,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(11.dp)
            )
        }
        Text(
            text = compactText,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
private fun InteractiveMetaPill(
    icon: ImageVector?,
    label: String,
    fg: Color,
    bg: Color,
    border: Color,
    onClick: (() -> Unit)?,
    trailingIcon: ImageVector? = null
) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .let { base -> if (onClick != null) base.clickable(onClick = onClick) else base }
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = label,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (trailingIcon != null) {
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun RoutePreviewTactileContent(
    preview: PreviewRouteResponse,
    routeId: Int?,
    routeName: String,
    useRoadOptimizer: Boolean,
    isPreviewing: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    onRouteNameChange: (String) -> Unit,
    onToggleRoadOptimizer: () -> Unit
) {
    val optimizerLabel = remember(preview) { previewOptimizerLabel(preview) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Nombre opcional de la ruta (en creación)
        if (routeId == null) {
            item(key = "preview-route-name") {
                RegiTactileCard(isDark = isDark, cornerRadius = 22.dp, contentPadding = PaddingValues(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DriveFileRenameOutline,
                                contentDescription = null,
                                tint = t.inkPlum,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "NOMBRE DE LA RUTA (OPCIONAL)",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.6.sp,
                                color = t.inkMuted
                            )
                        }
                        RegiCarvedWell(
                            isDark = isDark,
                            cornerRadius = 15.dp,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                if (routeName.isBlank()) {
                                    Text(
                                        text = "Ej. Ruta Poniente 2:00 PM (si lo dejas vacío se nombra sola)",
                                        fontFamily = Poppins,
                                        fontSize = 12.5.sp,
                                        color = t.inkMuted
                                    )
                                }
                                BasicTextField(
                                    value = routeName,
                                    onValueChange = onRouteNameChange,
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
                        }
                    }
                }
            }
        }

        // 2. Tarjeta Mapa + Switch Calles Reales + Métricas
        item(key = "preview-map-card") {
            RegiTactileCard(isDark = isDark, cornerRadius = 24.dp, contentPadding = PaddingValues(13.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Header del optimizador + Toggle Calles reales (ORS)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Recorrido propuesto",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = t.ink
                            )
                            Text(
                                text = optimizerLabel,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                color = if (useRoadOptimizer) t.inkPlum else t.inkBlue
                            )
                        }

                        // Pill interactiva Calles reales
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (useRoadOptimizer) {
                                        if (isDark) Color(0xFF513B69) else Mauve
                                    } else {
                                        if (isDark) Color(0xFF332B3E) else Color(0xFFF3EEF9)
                                    }
                                )
                                .border(
                                    1.2.dp,
                                    if (useRoadOptimizer) Mauve.copy(alpha = 0.7f) else t.wellBorder,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable(enabled = !isPreviewing, onClick = onToggleRoadOptimizer)
                                .padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = if (useRoadOptimizer) t.inkPlum else t.inkSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (useRoadOptimizer) "Calles reales ON" else "Calles reales",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (useRoadOptimizer) t.inkPlum else t.inkSecondary
                            )
                        }
                    }

                    // Mapa Google Maps
                    RoutePreviewGoogleMap(preview = preview, isDark = isDark)

                    // Métricas en 3 pozos
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PreviewMetricWell(
                            label = "Distancia",
                            value = formatRouteDistance(preview.totalDistanceMeters),
                            accent = t.inkBlue,
                            isDark = isDark,
                            t = t,
                            modifier = Modifier.weight(1f)
                        )
                        PreviewMetricWell(
                            label = "Tiempo",
                            value = formatRouteDuration(preview.totalDurationSeconds),
                            accent = t.inkPlum,
                            isDark = isDark,
                            t = t,
                            modifier = Modifier.weight(1f)
                        )
                        PreviewMetricWell(
                            label = "Cobro est.",
                            value = formatRouteMoney(previewExpectedCollection(preview)),
                            accent = t.inkMint,
                            isDark = isDark,
                            t = t,
                            modifier = Modifier.weight(1.15f)
                        )
                    }

                    if (!preview.optimizerMessage.isNullOrBlank()) {
                        Text(
                            text = preview.optimizerMessage,
                            fontFamily = Poppins,
                            fontSize = 11.sp,
                            color = t.inkSecondary
                        )
                    }

                    if (preview.stopsWithoutCoords > 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(13.dp))
                                .background(if (isDark) Color(0xFF4A3D25) else LemonChiffon.copy(alpha = 0.85f))
                                .padding(horizontal = 11.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOff,
                                contentDescription = null,
                                tint = t.inkAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${preview.stopsWithoutCoords} parada(s) quedaron al final por falta de coordenadas.",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.5.sp,
                                color = t.inkAmber
                            )
                        }
                    }
                }
            }
        }

        // 3. Aviso de paradas omitidas (si las hay)
        if (preview.skipped.isNotEmpty()) {
            item(key = "preview-skipped") {
                RegiCarvedWell(
                    isDark = isDark,
                    cornerRadius = 18.dp,
                    backgroundColor = if (isDark) Color(0xFF432A38) else Color(0xFFFFF0F6),
                    borderColor = BabyPink.copy(alpha = 0.65f),
                    contentPadding = PaddingValues(13.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = t.inkRose,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = "${preview.skipped.size} parada(s) no entraron",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = t.inkRose
                            )
                        }
                        preview.skipped.take(4).forEach { skipped ->
                            Text(
                                text = "• ${skipped.name}: ${skipped.reason}",
                                fontFamily = Poppins,
                                fontSize = 11.5.sp,
                                color = t.inkSecondary
                            )
                        }
                    }
                }
            }
        }

        // 4. Título orden propuesto
        item(key = "preview-stops-title") {
            Text(
                text = "ORDEN PROPUESTO (${preview.stops.size} PARADAS)",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 0.6.sp,
                color = t.inkMuted
            )
        }

        // 5. Paradas en el orden confirmado
        items(
            items = preview.stops,
            key = { "${it.kind}-${it.orderId}-${it.tandaParticipantId}-${it.sortOrder}" }
        ) { stop ->
            PreviewStopTactileCard(stop = stop, isDark = isDark, t = t)
        }
    }
}

@Composable
private fun RoutePreviewGoogleMap(
    preview: PreviewRouteResponse,
    isDark: Boolean
) {
    val context = LocalContext.current
    val cameraPositionState = rememberCameraPositionState()
    var mapLoaded by remember { mutableStateOf(false) }

    val stopPoints = remember(preview.stops) {
        preview.stops.mapNotNull { stop ->
            val lat = stop.latitude
            val lng = stop.longitude
            if (lat != null && lng != null) LatLng(lat, lng) else null
        }
    }
    val depotPoint = remember(preview.depotLatitude, preview.depotLongitude) {
        val lat = preview.depotLatitude
        val lng = preview.depotLongitude
        if (lat != null && lng != null) LatLng(lat, lng) else null
    }
    val routePoints = remember(preview.polylineEncoded, stopPoints) {
        preview.polylineEncoded
            ?.takeIf { it.isNotBlank() }
            ?.let(DirectionsManager::decodePolyline)
            ?.takeIf { it.isNotEmpty() }
            ?: stopPoints
    }
    val allPoints = remember(stopPoints, depotPoint) {
        buildList {
            depotPoint?.let(::add)
            addAll(stopPoints)
        }
    }

    LaunchedEffect(mapLoaded, allPoints) {
        if (!mapLoaded || allPoints.isEmpty()) return@LaunchedEffect
        if (allPoints.size == 1) {
            cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(allPoints.first(), 15f))
        } else {
            val bounds = LatLngBounds.builder().apply { allPoints.forEach(::include) }.build()
            cameraPositionState.animate(CameraUpdateFactory.newLatLngBounds(bounds, 72))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(242.dp)
            .clip(RoundedCornerShape(19.dp))
            .border(
                1.2.dp,
                if (isDark) Color.White.copy(alpha = 0.14f) else Color(0x40BEA0D4),
                RoundedCornerShape(19.dp)
            )
    ) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                mapToolbarEnabled = false,
                myLocationButtonEnabled = false
            ),
            onMapLoaded = { mapLoaded = true }
        ) {
            depotPoint?.let { depot ->
                Marker(
                    state = MarkerState(depot),
                    title = "Punto de salida",
                    snippet = "Inicio de la ruta",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET)
                )
            }

            preview.stops.forEach { stop ->
                val lat = stop.latitude
                val lng = stop.longitude
                if (lat != null && lng != null) {
                    Marker(
                        state = MarkerState(LatLng(lat, lng)),
                        title = "${stop.sortOrder}. ${stop.clientName}",
                        snippet = stop.clientAddress.orEmpty(),
                        icon = BitmapDescriptorFactory.fromBitmap(
                            MapUtils.createNumberedMarkerBitmap(context = context, number = stop.sortOrder)
                        )
                    )
                }
            }

            if (routePoints.size > 1) {
                Polyline(
                    points = routePoints,
                    color = Color(0xFFD65FA4),
                    width = 11f
                )
            }
        }
    }
}

@Composable
private fun PreviewMetricWell(
    label: String,
    value: String,
    accent: Color,
    isDark: Boolean,
    t: RegiTactilePalette,
    modifier: Modifier = Modifier
) {
    RegiCarvedWell(
        isDark = isDark,
        cornerRadius = 15.dp,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
        modifier = modifier
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label.uppercase(),
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp,
                letterSpacing = 0.4.sp,
                color = t.inkMuted,
                maxLines = 1
            )
            Text(
                text = value,
                fontFamily = Poppins,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.5.sp,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PreviewStopTactileCard(
    stop: PreviewStopDto,
    isDark: Boolean,
    t: RegiTactilePalette
) {
    val isTanda = stop.kind.equals("Tanda", ignoreCase = true)
    val badgeBg = when {
        !stop.hasCoords -> if (isDark) Color(0xFF4E4226) else LemonChiffon
        isTanda -> if (isDark) Color(0xFF4F3B63) else Mauve
        else -> if (isDark) Color(0xFF284D3D) else FrostedMint
    }
    val badgeFg = when {
        !stop.hasCoords -> t.inkAmber
        isTanda -> t.inkPlum
        else -> t.inkMint
    }

    RegiTactileCard(
        isDark = isDark,
        cornerRadius = 20.dp,
        lipDepth = 3.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(badgeBg)
                    .border(1.1.dp, Color.White.copy(alpha = if (isDark) 0.14f else 0.9f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${stop.sortOrder}",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp,
                    color = badgeFg
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stop.clientName,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = t.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stop.clientAddress?.takeIf { it.isNotBlank() } ?: "Sin dirección registrada",
                    fontFamily = Poppins,
                    fontSize = 11.5.sp,
                    color = if (stop.hasCoords) t.inkSecondary else t.inkAmber,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = previewStopPaymentLabel(stop),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = if (isTanda) t.inkPlum else t.inkMint,
                    maxLines = 1
                )
                Icon(
                    imageVector = if (stop.hasCoords) Icons.Rounded.MyLocation else Icons.Rounded.LocationOff,
                    contentDescription = null,
                    tint = if (stop.hasCoords) t.inkMint else t.inkAmber,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun BuilderBottomDock(
    routeId: Int?,
    summary: RouteBuilderSelectionSummary,
    isPreviewMode: Boolean,
    isPreviewing: Boolean,
    isSaving: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    onOpenSelectionReview: () -> Unit,
    onPreviewClick: () -> Unit,
    onBackToEdit: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasSelection = summary.selectedStops > 0

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0f to t.background.copy(alpha = 0f),
                        0.22f to t.background.copy(alpha = 0.94f),
                        1f to t.background
                    )
                )
            )
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Franja de resumen táctil (tocable para revisar selección)
        RegiCarvedWell(
            isDark = isDark,
            cornerRadius = 16.dp,
            backgroundColor = if (isDark) Color(0xEE31293B) else Color(0xF5FFFFFF),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            onClick = if (hasSelection && !isPreviewMode) onOpenSelectionReview else null
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (hasSelection) {
                            "${summary.selectedStops} ${if (summary.selectedStops == 1) "parada" else "paradas"} · ${formatRouteMoney(summary.expectedCollection)}"
                        } else {
                            "Elige pedidos o tandas para armar la ruta"
                        },
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = if (hasSelection) t.ink else t.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (hasSelection && (summary.missingBags > 0 || summary.missingCoordinates > 0)) {
                        Text(
                            text = buildList {
                                if (summary.missingBags > 0) add("${summary.missingBags} sin bolsas")
                                if (summary.missingCoordinates > 0) add("${summary.missingCoordinates} sin GPS")
                            }.joinToString(" · "),
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.5.sp,
                            color = t.inkAmber
                        )
                    }
                }
                if (hasSelection && !isPreviewMode) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isDark) Color(0xFF443754) else Color(0xFFF3E7FD))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Ver",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = t.inkPlum
                        )
                        Icon(
                            imageVector = Icons.Rounded.ExpandLess,
                            contentDescription = null,
                            tint = t.inkPlum,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // Botones gemelos 3D Burbuja
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isPreviewMode) {
                RegiCompactBubbleButton(
                    text = "Editar",
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    tone = RegiPastelTone.NEUTRAL,
                    isDark = isDark,
                    enabled = !isSaving,
                    height = 50.dp,
                    cornerRadius = 19.dp,
                    onClick = onBackToEdit,
                    modifier = Modifier.weight(0.82f)
                )
                RegiCompactBubbleButton(
                    text = if (routeId == null) "Confirmar ruta" else "Guardar ruta",
                    icon = Icons.Rounded.Check,
                    tone = RegiPastelTone.MINT,
                    isDark = isDark,
                    enabled = hasSelection && !isSaving && !isPreviewing,
                    isLoading = isSaving,
                    height = 50.dp,
                    cornerRadius = 19.dp,
                    onClick = onSaveClick,
                    modifier = Modifier.weight(1.38f)
                )
            } else {
                RegiCompactBubbleButton(
                    text = "Preview",
                    icon = Icons.Rounded.Map,
                    tone = RegiPastelTone.BLUE,
                    isDark = isDark,
                    enabled = hasSelection && !isPreviewing && !isSaving,
                    isLoading = isPreviewing,
                    height = 50.dp,
                    cornerRadius = 19.dp,
                    onClick = onPreviewClick,
                    modifier = Modifier.weight(0.95f)
                )
                RegiCompactBubbleButton(
                    text = if (routeId == null) "Crear ruta" else "Guardar",
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    badgeText = if (hasSelection) "${summary.selectedStops}" else null,
                    tone = RegiPastelTone.MINT,
                    isDark = isDark,
                    enabled = hasSelection && !isSaving && !isPreviewing,
                    isLoading = isSaving,
                    height = 50.dp,
                    cornerRadius = 19.dp,
                    onClick = onSaveClick,
                    modifier = Modifier.weight(1.25f)
                )
            }
        }
    }
}

@Composable
private fun BuilderEmptyStateCard(
    title: String,
    subtitle: String,
    isDark: Boolean,
    t: RegiTactilePalette,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    RegiTactileCard(isDark = isDark, cornerRadius = 24.dp, contentPadding = PaddingValues(22.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(if (isDark) Color(0xFF3E344C) else Color(0xFFF4ECFA)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Route,
                    contentDescription = null,
                    tint = t.inkPlum,
                    modifier = Modifier.size(25.dp)
                )
            }
            Text(
                text = title,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = t.ink
            )
            Text(
                text = subtitle,
                fontFamily = Poppins,
                fontSize = 12.5.sp,
                color = t.inkSecondary
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(4.dp))
                RegiCompactBubbleButton(
                    text = actionLabel,
                    tone = RegiPastelTone.MAUVE,
                    isDark = isDark,
                    height = 42.dp,
                    cornerRadius = 15.dp,
                    onClick = onAction
                )
            }
        }
    }
}

@Composable
private fun BuilderLoadingSkeleton(isDark: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(if (isDark) Color(0xFF352D40) else Color(0xFFEFE8F6))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (isDark) Color(0xFF322A3C) else Color(0xFFF3EDF9))
        )
        repeat(5) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(if (isDark) Color(0xFF332B3E) else Color(0xFFF4EEF9))
            )
        }
    }
}
