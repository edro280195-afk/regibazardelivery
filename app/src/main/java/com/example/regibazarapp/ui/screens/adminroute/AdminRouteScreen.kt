package com.example.regibazarapp.ui.screens.adminroute

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.regibazarapp.data.models.LabelPrintMethod
import com.example.regibazarapp.data.models.OrderPackageDto
import com.example.regibazarapp.data.models.RouteDeliveryDto
import com.example.regibazarapp.data.models.RouteListDto
import com.example.regibazarapp.labelprint.LabelOutputController
import com.example.regibazarapp.ui.components.DirectPackageLabelPrintCard
import com.example.regibazarapp.ui.components.DirectPrinterPickerDialog
import com.example.regibazarapp.ui.components.LabelOutputPreviewDialog
import com.example.regibazarapp.ui.components.RegiCarvedWell
import com.example.regibazarapp.ui.components.RegiCompactBubbleButton
import com.example.regibazarapp.ui.components.RegiLivePulseDot
import com.example.regibazarapp.ui.components.RegiPastelTile
import com.example.regibazarapp.ui.components.RegiPastelTone
import com.example.regibazarapp.ui.components.RegiScreenAuroraBackdrop
import com.example.regibazarapp.ui.components.RegiTactileCard
import com.example.regibazarapp.ui.components.RegiTactileFilterPill
import com.example.regibazarapp.ui.components.RegiTactileIconButton
import com.example.regibazarapp.ui.components.RegiTactilePalette
import com.example.regibazarapp.ui.components.RegiTactileProgressBar
import com.example.regibazarapp.ui.components.StartRouteFundDialog
import com.example.regibazarapp.ui.components.rememberRegiTactilePalette
import com.example.regibazarapp.ui.screens.routes.SheetActionItem
import com.example.regibazarapp.ui.screens.routes.formatShortMoney
import com.example.regibazarapp.ui.theme.BabyPink
import com.example.regibazarapp.ui.theme.FrostedMint
import com.example.regibazarapp.ui.theme.IcyBlue
import com.example.regibazarapp.ui.theme.LemonChiffon
import com.example.regibazarapp.ui.theme.LocalThemeController
import com.example.regibazarapp.ui.theme.Mauve
import com.example.regibazarapp.ui.theme.Poppins
import com.example.regibazarapp.ui.theme.regiBazar2026Palette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminRouteScreen(
    routeId: Int,
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    onOpenDriver: (String) -> Unit,
    onDeleted: () -> Unit,
    onOpenChat: (String) -> Unit = onOpenDriver,
    onOpenSummary: (String) -> Unit = onOpenDriver,
    viewModel: AdminRouteViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val themeController = LocalThemeController.current
    val isDark = themeController.isDark
    val t = rememberRegiTactilePalette(isDark)
    val legacyPalette = regiBazar2026Palette()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val labelOutput = remember(context) { LabelOutputController(context) }

    var isReorderMode by rememberSaveable { mutableStateOf(false) }
    var selectedFilterName by rememberSaveable { mutableStateOf(AdminStopFilter.ALL.name) }
    var expandedStopIds by remember { mutableStateOf(setOf<Int>()) }
    var expandAllEnabled by remember { mutableStateOf(false) }

    var showStartFundDialog by remember { mutableStateOf(false) }
    var showFinancialSheet by remember { mutableStateOf(false) }
    var showLabelsSheet by remember { mutableStateOf(false) }
    var showOptionsSheet by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showLiquidateDialog by remember { mutableStateOf(false) }
    var showPrinterPicker by remember { mutableStateOf(false) }
    var removeCandidate by remember { mutableStateOf<RouteDeliveryDto?>(null) }
    var noteCandidate by remember { mutableStateOf<RouteDeliveryDto?>(null) }

    val bluetoothPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showPrinterPicker = true
            viewModel.loadPairedPrinters()
        } else {
            viewModel.reportLabelOutputError("Autoriza Bluetooth para configurar la impresora directa.")
        }
    }

    fun openPrinterPicker() {
        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            bluetoothPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            showPrinterPicker = true
            viewModel.loadPairedPrinters()
        }
    }

    BackHandler(enabled = isReorderMode) {
        isReorderMode = false
    }

    LaunchedEffect(routeId) {
        viewModel.initialize(routeId)
    }

    LaunchedEffect(uiState.error, uiState.message) {
        val feedback = uiState.message
            ?: uiState.error?.takeIf { uiState.route != null }
        if (!feedback.isNullOrBlank()) {
            snackbarHostState.showSnackbar(feedback)
            viewModel.clearFeedback()
        }
    }

    LaunchedEffect(uiState.routeDeleted) {
        if (uiState.routeDeleted) onDeleted()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Fondo pastel aurora edge-to-edge
        RegiScreenAuroraBackdrop(isDark = isDark)

        AnimatedContent(
            targetState = isReorderMode && uiState.route != null,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            label = "admin-route-mode-switch"
        ) { inReorderStudio ->
            val route = uiState.route
            if (inReorderStudio && route != null) {
                AdminRouteReorderStudio(
                    deliveries = route.deliveries,
                    isWorking = uiState.isWorking,
                    isDark = isDark,
                    t = t,
                    onClose = { isReorderMode = false },
                    onAutoOptimize = {
                        viewModel.optimize()
                        isReorderMode = false
                    },
                    onSaveOrder = { orderedIds ->
                        viewModel.saveBatchReorder(orderedIds) {
                            isReorderMode = false
                        }
                    }
                )
            } else {
                AdminRouteDetailMain(
                    routeId = routeId,
                    uiState = uiState,
                    selectedFilter = AdminStopFilter.valueOf(selectedFilterName),
                    expandedStopIds = expandedStopIds,
                    expandAllEnabled = expandAllEnabled,
                    isDark = isDark,
                    t = t,
                    onBack = onBack,
                    onRefresh = { viewModel.loadRoute(showLoading = false) },
                    onOpenChat = { route?.driverToken?.let(onOpenChat) },
                    onOpenOptions = { showOptionsSheet = true },
                    onOpenFinancial = { showFinancialSheet = true },
                    onOptimize = viewModel::optimize,
                    onEditStops = { route?.let { onEdit(it.id) } },
                    onOpenCashFund = { showStartFundDialog = true },
                    onOpenLabels = { showLabelsSheet = true },
                    onSelectFilter = { selectedFilterName = it.name },
                    onToggleExpandAll = {
                        val allIds = route?.deliveries.orEmpty().map { it.deliveryId }.toSet()
                        if (expandAllEnabled) {
                            expandAllEnabled = false
                            expandedStopIds = emptySet()
                        } else {
                            expandAllEnabled = true
                            expandedStopIds = allIds
                        }
                    },
                    onEnterReorder = { isReorderMode = true },
                    onToggleStop = { deliveryId ->
                        val next = if (deliveryId in expandedStopIds) {
                            expandedStopIds - deliveryId
                        } else {
                            expandedStopIds + deliveryId
                        }
                        expandedStopIds = next
                        expandAllEnabled = route != null &&
                            route.deliveries.isNotEmpty() &&
                            next.size == route.deliveries.size
                    },
                    onPrintPackage = viewModel::printPackage,
                    onPreviewPackage = viewModel::preparePackageLabel,
                    onEditNote = { noteCandidate = it },
                    onDirections = { openDirections(context, it) },
                    onCall = { phone -> openPhoneDialer(context, phone) },
                    onWhatsApp = { phone, name -> openWhatsApp(context, phone, name) },
                    onRemoveStop = { removeCandidate = it },
                    onPrimaryDockAction = {
                        route?.let { r ->
                            val isClosed = r.status.equals("Completed", true) || r.status.equals("Canceled", true)
                            if (isClosed) onOpenSummary(r.driverToken) else onOpenDriver(r.driverToken)
                        }
                    }
                )
            }
        }

        // Snackbar flotante sobre el dock inferior
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 86.dp)
        )
    }

    // ── Diálogos y Sheets conservados + nuevos ──
    val route = uiState.route

    if (showStartFundDialog && route != null) {
        val initialRate = route.dailyExchangeRate ?: route.initialExchangeRate ?: 18.0
        StartRouteFundDialog(
            initialExchangeRate = initialRate,
            onDismiss = { showStartFundDialog = false },
            onConfirmStart = { req ->
                showStartFundDialog = false
                viewModel.startRoute(req)
            }
        )
    }

    if (showFinancialSheet && route != null) {
        FinancialTransparencySheet(
            route = route,
            isDark = isDark,
            t = t,
            onDismiss = { showFinancialSheet = false },
            onOpenSummary = {
                showFinancialSheet = false
                onOpenSummary(route.driverToken)
            },
            onOpenCashFund = {
                showFinancialSheet = false
                showStartFundDialog = true
            }
        )
    }

    if (showLabelsSheet && route != null) {
        LabelsPrintBottomSheet(
            route = route,
            uiState = uiState,
            legacyPalette = legacyPalette,
            isDark = isDark,
            t = t,
            onDismiss = { showLabelsSheet = false },
            onPrintAll = viewModel::printAllRoutePackages,
            onRetryFailed = viewModel::retryFailedDirectPrints,
            onConfigurePrinter = ::openPrinterPicker
        )
    }

    if (showOptionsSheet && route != null) {
        RouteDetailOptionsSheet(
            route = route,
            isDark = isDark,
            t = t,
            onDismiss = { showOptionsSheet = false },
            onRename = {
                showOptionsSheet = false
                showRenameDialog = true
            },
            onShare = {
                showOptionsSheet = false
                shareRoute(context, route)
            },
            onOpenSummary = {
                showOptionsSheet = false
                onOpenSummary(route.driverToken)
            },
            onLiquidate = {
                showOptionsSheet = false
                showLiquidateDialog = true
            },
            onDelete = {
                showOptionsSheet = false
                showDeleteDialog = true
            }
        )
    }

    if (showRenameDialog && route != null) {
        RenameAdminRouteDialog(
            route = route,
            t = t,
            onDismiss = { showRenameDialog = false },
            onConfirm = { newName ->
                showRenameDialog = false
                viewModel.renameRoute(newName)
            }
        )
    }

    noteCandidate?.let { delivery ->
        EditDeliveryNoteDialog(
            delivery = delivery,
            t = t,
            onDismiss = { noteCandidate = null },
            onConfirm = { updatedNote ->
                noteCandidate = null
                viewModel.updateDeliveryNotes(delivery.deliveryId, updatedNote)
            }
        )
    }

    removeCandidate?.let { delivery ->
        val isFailedStop = delivery.status.equals("NotDelivered", ignoreCase = true)
        AlertDialog(
            onDismissRequest = { removeCandidate = null },
            icon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = t.inkRose) },
            title = {
                Text(
                    text = if (isFailedStop) "Quitar entrega fallida" else "Quitar parada",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    color = t.ink
                )
            },
            text = {
                Text(
                    text = if (isFailedStop) {
                        "¿Quitar el intento fallido de ${delivery.clientName} de esta ruta? El pedido y sus bolsas volverán a quedar libres para agregarlo a otra ruta."
                    } else {
                        "¿Retirar a ${delivery.clientName} de esta ruta? El pedido quedará disponible en el tablero."
                    },
                    fontFamily = Poppins,
                    fontSize = 13.sp,
                    color = t.inkSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = delivery
                        removeCandidate = null
                        viewModel.removeDelivery(target)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD94A7B), contentColor = Color.White)
                ) {
                    Text("Quitar", fontFamily = Poppins, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { removeCandidate = null }) {
                    Text("Cancelar", fontFamily = Poppins, color = t.inkSecondary)
                }
            },
            containerColor = t.sheetTop,
            shape = RoundedCornerShape(26.dp)
        )
    }

    if (showLiquidateDialog && route != null) {
        AlertDialog(
            onDismissRequest = { showLiquidateDialog = false },
            icon = { Icon(Icons.Rounded.TaskAlt, contentDescription = null, tint = t.inkMint) },
            title = {
                Text("Liquidar ${route.displayName}", fontFamily = Poppins, fontWeight = FontWeight.Bold, color = t.ink)
            },
            text = {
                Text(
                    "Esto marcará la ruta como completada y cerrará las entregas pendientes. ¿Deseas continuar?",
                    fontFamily = Poppins,
                    fontSize = 13.sp,
                    color = t.inkSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLiquidateDialog = false
                        viewModel.liquidate()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4BB583), contentColor = Color.White)
                ) {
                    Text("Liquidar ruta", fontFamily = Poppins, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLiquidateDialog = false }) {
                    Text("Cancelar", fontFamily = Poppins, color = t.inkSecondary)
                }
            },
            containerColor = t.sheetTop,
            shape = RoundedCornerShape(26.dp)
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = t.inkRose) },
            title = {
                Text(
                    "Eliminar ${route?.displayName ?: "ruta #$routeId"}",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    color = t.ink
                )
            },
            text = {
                Text(
                    "Los pedidos pendientes regresarán al tablero. Esta acción no se puede deshacer.",
                    fontFamily = Poppins,
                    fontSize = 13.sp,
                    color = t.inkSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteRoute()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD94A7B), contentColor = Color.White)
                ) {
                    Text("Eliminar definitivamente", fontFamily = Poppins, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar", fontFamily = Poppins, color = t.inkSecondary)
                }
            },
            containerColor = t.sheetTop,
            shape = RoundedCornerShape(26.dp)
        )
    }

    uiState.labelPreview?.let { preview ->
        LabelOutputPreviewDialog(
            preview = preview,
            onDismiss = viewModel::dismissLabelPreview,
            onShare = {
                runCatching { labelOutput.shareWithPrinterApp(preview.bitmap, preview.title) }
                    .onSuccess {
                        viewModel.registerLabelOutput(LabelPrintMethod.SystemShare)
                        viewModel.dismissLabelPreview()
                    }
                    .onFailure { viewModel.reportLabelOutputError(it.message ?: "No pudimos compartir la etiqueta.") }
            },
            onSystemPrint = {
                runCatching { labelOutput.openSystemPrint(preview.bitmap, preview.profile, preview.title) }
                    .onSuccess {
                        viewModel.registerLabelOutput(LabelPrintMethod.NativeSystemPrint)
                        viewModel.dismissLabelPreview()
                    }
                    .onFailure { viewModel.reportLabelOutputError(it.message ?: "No pudimos abrir la impresión de Android.") }
            }
        )
    }

    if (showPrinterPicker) {
        DirectPrinterPickerDialog(
            title = "Impresora AIYIN E40 Pro",
            printers = uiState.pairedPrinters,
            isLoading = uiState.isLoadingPairedPrinters,
            settings = uiState.directPrinterSettings,
            palette = legacyPalette,
            onSelect = { printer ->
                viewModel.saveDirectPrinter(printer)
                showPrinterPicker = false
            },
            onClear = {
                viewModel.clearDirectPrinter()
                showPrinterPicker = false
            },
            onRefresh = viewModel::loadPairedPrinters,
            onDismiss = { showPrinterPicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminRouteDetailMain(
    routeId: Int,
    uiState: AdminRouteUiState,
    selectedFilter: AdminStopFilter,
    expandedStopIds: Set<Int>,
    expandAllEnabled: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenOptions: () -> Unit,
    onOpenFinancial: () -> Unit,
    onOptimize: () -> Unit,
    onEditStops: () -> Unit,
    onOpenCashFund: () -> Unit,
    onOpenLabels: () -> Unit,
    onSelectFilter: (AdminStopFilter) -> Unit,
    onToggleExpandAll: () -> Unit,
    onEnterReorder: () -> Unit,
    onToggleStop: (Int) -> Unit,
    onPrintPackage: (packageId: String, clientName: String, packageNumber: Int) -> Unit,
    onPreviewPackage: (packageId: String, clientName: String, packageNumber: Int) -> Unit,
    onEditNote: (RouteDeliveryDto) -> Unit,
    onDirections: (RouteDeliveryDto) -> Unit,
    onCall: (String) -> Unit,
    onWhatsApp: (String, String) -> Unit,
    onRemoveStop: (RouteDeliveryDto) -> Unit,
    onPrimaryDockAction: () -> Unit
) {
    val route = uiState.route

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // ── Header táctil compacto (cero texto apretado) ──
            DetailTopHeader(
                routeId = routeId,
                route = route,
                isDark = isDark,
                t = t,
                onBack = onBack,
                onOpenChat = onOpenChat,
                onOpenOptions = onOpenOptions
            )

            if (uiState.isWorking || uiState.isPreparingLabel) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp)
                        .height(3.dp)
                        .clip(CircleShape),
                    color = Mauve,
                    trackColor = t.wellBg
                )
            }

            when {
                uiState.isLoading -> DetailLoadingSkeleton(isDark = isDark)

                route == null -> DetailErrorView(
                    message = uiState.error ?: "No pude cargar esta ruta.",
                    isDark = isDark,
                    t = t,
                    onRetry = onRefresh
                )

                else -> {
                    val sortedDeliveries = remember(route.deliveries) {
                        route.deliveries.sortedBy { it.sortOrder }
                    }
                    val visibleDeliveries = remember(sortedDeliveries, selectedFilter) {
                        filterAdminStops(sortedDeliveries, selectedFilter)
                    }
                    val nextActiveId = remember(sortedDeliveries) {
                        sortedDeliveries.firstOrNull {
                            !it.status.equals("Delivered", true) && !it.status.equals("NotDelivered", true)
                        }?.deliveryId
                    }
                    val isClosed = route.status.equals("Completed", true) || route.status.equals("Canceled", true)
                    val packageCount = remember(route) {
                        route.deliveries.sumOf { it.packages.orEmpty().size }
                    }
                    val incidentsCount = remember(sortedDeliveries) {
                        filterAdminStops(sortedDeliveries, AdminStopFilter.INCIDENTS).size
                    }

                    PullToRefreshBox(
                        isRefreshing = uiState.isRefreshing,
                        onRefresh = onRefresh,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 4.dp,
                                bottom = 114.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(11.dp)
                        ) {
                            if (!uiState.notice.isNullOrBlank()) {
                                item(key = "detail-offline") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(15.dp))
                                            .background(if (isDark) LemonChiffon.copy(alpha = 0.16f) else LemonChiffon.copy(alpha = 0.85f))
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = t.inkAmber, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = uiState.notice.orEmpty(),
                                            fontFamily = Poppins,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.5.sp,
                                            color = t.inkAmber
                                        )
                                    }
                                }
                            }

                            // 1. Cockpit Financiero + Progreso (tappable para Transparencia Financiera)
                            item(key = "financial-cockpit") {
                                FinancialCockpitCard(
                                    route = route,
                                    isDark = isDark,
                                    t = t,
                                    onClick = onOpenFinancial
                                )
                            }

                            // 2. Panel de Mando 4 Baldosas Pastel Bento
                            item(key = "command-deck") {
                                CommandDeckRow(
                                    isClosed = isClosed,
                                    packageCount = packageCount,
                                    isPrinterConfigured = uiState.directPrinterSettings.isConfigured,
                                    isDark = isDark,
                                    t = t,
                                    onOptimize = onOptimize,
                                    onEditStops = onEditStops,
                                    onOpenCashFund = onOpenCashFund,
                                    onOpenLabels = onOpenLabels
                                )
                            }

                            // 3. Toolbar de Paradas: «N paradas» + «Ver todo» (Rayos-X) + «Reordenar»
                            item(key = "stops-toolbar") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${sortedDeliveries.size} PARADAS",
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        letterSpacing = 0.5.sp,
                                        color = t.inkSecondary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        ToolbarMiniPill(
                                            label = if (expandAllEnabled) "Ocultar" else "Ver todo",
                                            icon = if (expandAllEnabled) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            active = expandAllEnabled,
                                            isDark = isDark,
                                            t = t,
                                            onClick = onToggleExpandAll
                                        )
                                        if (!isClosed && sortedDeliveries.size >= 2) {
                                            ToolbarMiniPill(
                                                label = "Reordenar",
                                                icon = Icons.Rounded.SwapVert,
                                                active = true,
                                                isDark = isDark,
                                                t = t,
                                                onClick = onEnterReorder
                                            )
                                        }
                                    }
                                }
                            }

                            // 4. Tira de Filtros Inteligentes
                            item(key = "stop-filters") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    RegiTactileFilterPill(
                                        label = "Todas",
                                        selected = selectedFilter == AdminStopFilter.ALL,
                                        isDark = isDark,
                                        onClick = { onSelectFilter(AdminStopFilter.ALL) }
                                    )
                                    RegiTactileFilterPill(
                                        label = "Pendientes",
                                        selected = selectedFilter == AdminStopFilter.PENDING,
                                        isDark = isDark,
                                        onClick = { onSelectFilter(AdminStopFilter.PENDING) }
                                    )
                                    RegiTactileFilterPill(
                                        label = "Por cobrar",
                                        selected = selectedFilter == AdminStopFilter.WITH_BALANCE,
                                        isDark = isDark,
                                        tone = RegiPastelTone.LEMON,
                                        onClick = { onSelectFilter(AdminStopFilter.WITH_BALANCE) }
                                    )
                                    RegiTactileFilterPill(
                                        label = "Entregadas",
                                        selected = selectedFilter == AdminStopFilter.DELIVERED,
                                        isDark = isDark,
                                        tone = RegiPastelTone.MINT,
                                        onClick = { onSelectFilter(AdminStopFilter.DELIVERED) }
                                    )
                                    if (incidentsCount > 0) {
                                        RegiTactileFilterPill(
                                            label = "Alertas ($incidentsCount)",
                                            selected = selectedFilter == AdminStopFilter.INCIDENTS,
                                            isDark = isDark,
                                            tone = RegiPastelTone.PINK,
                                            onClick = { onSelectFilter(AdminStopFilter.INCIDENTS) }
                                        )
                                    }
                                }
                            }

                            // 5. Tarjetas Rayos-X por parada
                            if (visibleDeliveries.isEmpty()) {
                                item(key = "no-stops-filtered") {
                                    RegiTactileCard(isDark = isDark, contentPadding = PaddingValues(18.dp)) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "No hay paradas en este filtro",
                                                fontFamily = Poppins,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = t.ink
                                            )
                                            TextButton(onClick = { onSelectFilter(AdminStopFilter.ALL) }) {
                                                Text("Mostrar todas", fontFamily = Poppins, fontWeight = FontWeight.Bold, color = t.inkPlum)
                                            }
                                        }
                                    }
                                }
                            } else {
                                itemsIndexed(
                                    items = visibleDeliveries,
                                    key = { _, d -> d.deliveryId }
                                ) { _, delivery ->
                                    val isExpanded = delivery.deliveryId in expandedStopIds
                                    val isNext = delivery.deliveryId == nextActiveId
                                    val isFailedStop = delivery.status.equals("NotDelivered", true)
                                    val isDeliveredStop = delivery.status.equals("Delivered", true)
                                    StopXRayCard(
                                        delivery = delivery,
                                        isNext = isNext,
                                        isExpanded = isExpanded,
                                        canRemove = !isDeliveredStop && (!isClosed || isFailedStop),
                                        isPrinterConfigured = uiState.directPrinterSettings.isConfigured,
                                        isDark = isDark,
                                        t = t,
                                        onToggleExpand = { onToggleStop(delivery.deliveryId) },
                                        onPrintPackage = { pkg ->
                                            onPrintPackage(pkg.id, delivery.clientName, pkg.packageNumber)
                                        },
                                        onPreviewPackage = { pkg ->
                                            onPreviewPackage(pkg.id, delivery.clientName, pkg.packageNumber)
                                        },
                                        onEditNote = { onEditNote(delivery) },
                                        onDirections = { onDirections(delivery) },
                                        onCall = { delivery.clientPhone?.let(onCall) },
                                        onWhatsApp = { delivery.clientPhone?.let { onWhatsApp(it, delivery.clientName) } },
                                        onRemove = { onRemoveStop(delivery) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ── Sticky Bottom 3D Bubble CTA Dock ──
        if (route != null) {
            val isClosed = route.status.equals("Completed", true) || route.status.equals("Canceled", true)
            val isActive = route.status.equals("Active", true)
            val nextPos = remember(route.deliveries) {
                nextActiveStopPosition(route.deliveries.sortedBy { it.sortOrder })
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0f to t.background.copy(alpha = 0f),
                                0.30f to t.background.copy(alpha = 0.94f),
                                1f to t.background
                            )
                        )
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                RegiCompactBubbleButton(
                    text = when {
                        isClosed -> "Ver corte y resumen"
                        isActive -> "Continuar reparto"
                        else -> "Abrir modo reparto"
                    },
                    icon = if (isClosed) Icons.AutoMirrored.Rounded.ReceiptLong else Icons.Rounded.PlayArrow,
                    badgeText = if (!isClosed && route.deliveries.isNotEmpty()) "Parada #$nextPos" else null,
                    tone = RegiPastelTone.MINT,
                    isDark = isDark,
                    height = 52.dp,
                    cornerRadius = 20.dp,
                    onClick = onPrimaryDockAction,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun DetailTopHeader(
    routeId: Int,
    route: RouteListDto?,
    isDark: Boolean,
    t: RegiTactilePalette,
    onBack: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenOptions: () -> Unit
) {
    val isActive = route?.status.equals("Active", ignoreCase = true)
    val totalItems = remember(route) { route?.let(::routeTotalItemsCount) ?: 0 }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        RegiTactileIconButton(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "Volver a rutas",
            isDark = isDark,
            onClick = onBack
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = route?.displayName ?: "Ruta #$routeId",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = t.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (route != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                when (adminRouteStatusTone(route.status)) {
                                    AdminRouteStatusTone.ACTIVE -> if (isDark) Mauve.copy(alpha = 0.24f) else Mauve.copy(alpha = 0.52f)
                                    AdminRouteStatusTone.COMPLETED -> if (isDark) FrostedMint.copy(alpha = 0.22f) else FrostedMint.copy(alpha = 0.85f)
                                    AdminRouteStatusTone.CANCELED -> if (isDark) BabyPink.copy(alpha = 0.22f) else BabyPink.copy(alpha = 0.36f)
                                    AdminRouteStatusTone.PENDING -> if (isDark) LemonChiffon.copy(alpha = 0.20f) else LemonChiffon.copy(alpha = 0.90f)
                                }
                            )
                            .padding(horizontal = 7.dp, vertical = 1.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isActive) RegiLivePulseDot(size = 5.dp)
                        Text(
                            text = adminRouteStatusLabel(route.status),
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = when (adminRouteStatusTone(route.status)) {
                                AdminRouteStatusTone.ACTIVE -> t.inkPlum
                                AdminRouteStatusTone.COMPLETED -> t.inkMint
                                AdminRouteStatusTone.CANCELED -> t.inkRose
                                AdminRouteStatusTone.PENDING -> t.inkAmber
                            }
                        )
                    }
                    Text(
                        text = "${route.totalCount} paradas · $totalItems art.",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = t.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (route != null) {
            RegiTactileIconButton(
                icon = Icons.AutoMirrored.Rounded.Chat,
                contentDescription = "Chat de ruta",
                isDark = isDark,
                badgeCount = route.resolvedChatCount,
                onClick = onOpenChat
            )
            RegiTactileIconButton(
                icon = Icons.Rounded.MoreVert,
                contentDescription = "Más acciones de la ruta",
                isDark = isDark,
                onClick = onOpenOptions
            )
        }
    }
}

@Composable
private fun FinancialCockpitCard(
    route: RouteListDto,
    isDark: Boolean,
    t: RegiTactilePalette,
    onClick: () -> Unit
) {
    val expected = remember(route) { adminExpectedCollection(route) }
    val total = route.totalCount.coerceAtLeast(1)
    val deliveredFrac = route.deliveredCount.toFloat() / total.toFloat()
    val failedFrac = route.failedCount.toFloat() / total.toFloat()
    val pct = ((route.deliveredCount * 100f) / total).toInt().coerceIn(0, 100)

    RegiTactileCard(
        isDark = isDark,
        cornerRadius = 25.dp,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${route.deliveredCount} de ${route.totalCount} paradas · $pct%",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = t.ink
                )
                Text(
                    text = if (route.failedCount > 0) {
                        "${route.failedCount} incidencia(s) · Ver caja →"
                    } else {
                        "Ver desglose →"
                    },
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = if (route.failedCount > 0) t.inkRose else t.inkPlum
                )
            }

            RegiTactileProgressBar(
                deliveredFraction = deliveredFrac,
                failedFraction = failedFrac,
                isDark = isDark
            )

            RegiCarvedWell(
                isDark = isDark,
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CockpitLedgerCell(
                        label = "Por cobrar",
                        value = formatShortMoney(expected),
                        sub = "en calle",
                        color = t.inkAmber,
                        t = t,
                        modifier = Modifier.weight(1f)
                    )
                    Box(Modifier.width(1.dp).height(34.dp).background(t.divider))
                    CockpitLedgerCell(
                        label = "Cobrado",
                        value = formatShortMoney(route.resolvedCollectedTotal),
                        sub = "Ef. y Tr.",
                        color = t.inkMint,
                        t = t,
                        modifier = Modifier.weight(1f)
                    )
                    Box(Modifier.width(1.dp).height(34.dp).background(t.divider))
                    CockpitLedgerCell(
                        label = "Caja",
                        value = formatShortMoney(route.resolvedInitialCash),
                        sub = if (route.resolvedExpensesTotal > 0.0) {
                            "-${formatShortMoney(route.resolvedExpensesTotal)} gastos"
                        } else {
                            "sin gastos"
                        },
                        color = t.inkPlum,
                        t = t,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CockpitLedgerCell(
    label: String,
    value: String,
    sub: String,
    color: Color,
    t: RegiTactilePalette,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            color = t.inkSecondary
        )
        Text(
            text = value,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = sub,
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = 9.5.sp,
            color = t.inkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CommandDeckRow(
    isClosed: Boolean,
    packageCount: Int,
    isPrinterConfigured: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    onOptimize: () -> Unit,
    onEditStops: () -> Unit,
    onOpenCashFund: () -> Unit,
    onOpenLabels: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (!isClosed) {
            CommandBentoTile(
                icon = Icons.Rounded.AutoFixHigh,
                label = "Optimizar",
                tone = RegiPastelTone.MAUVE,
                isDark = isDark,
                onClick = onOptimize,
                modifier = Modifier.weight(1f)
            )
            CommandBentoTile(
                icon = Icons.Rounded.Edit,
                label = "Armar",
                tone = RegiPastelTone.BLUE,
                isDark = isDark,
                onClick = onEditStops,
                modifier = Modifier.weight(1f)
            )
            CommandBentoTile(
                icon = Icons.Rounded.AccountBalanceWallet,
                label = "Caja",
                tone = RegiPastelTone.LEMON,
                isDark = isDark,
                onClick = onOpenCashFund,
                modifier = Modifier.weight(1f)
            )
        }
        CommandBentoTile(
            icon = Icons.Rounded.Print,
            label = "Etiquetas",
            badge = if (packageCount > 0) packageCount.toString() else if (isPrinterConfigured) "E40" else null,
            tone = RegiPastelTone.PINK,
            isDark = isDark,
            onClick = onOpenLabels,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CommandBentoTile(
    icon: ImageVector,
    label: String,
    tone: RegiPastelTone,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null
) {
    val ink = when (tone) {
        RegiPastelTone.MAUVE -> if (isDark) Color(0xFFF3E2FF) else Color(0xFF5B326C)
        RegiPastelTone.BLUE -> if (isDark) Color(0xFFDDF4FF) else Color(0xFF23536D)
        RegiPastelTone.LEMON -> if (isDark) Color(0xFFFFF8CC) else Color(0xFF6E5114)
        RegiPastelTone.PINK -> if (isDark) Color(0xFFFFD8EA) else Color(0xFF82254B)
        else -> Color(0xFF1D4434)
    }

    RegiPastelTile(
        tone = tone,
        isDark = isDark,
        onClick = onClick,
        modifier = modifier,
        cornerRadius = 19.dp,
        lipDepth = 3.5.dp,
        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = if (isDark) 0.16f else 0.76f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = ink, modifier = Modifier.size(17.dp))
                }
                Text(
                    text = label,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    color = ink,
                    maxLines = 1
                )
            }
            if (!badge.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 2.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = if (isDark) 0.24f else 0.92f))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = badge,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = ink
                    )
                }
            }
        }
    }
}

@Composable
private fun ToolbarMiniPill(
    label: String,
    icon: ImageVector,
    active: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(11.dp)
    val bg = if (active) {
        if (isDark) Brush.linearGradient(listOf(Color(0xFF533D69), Color(0xFF422F56)))
        else Brush.linearGradient(listOf(Color(0xFFF3DCFE), Mauve))
    } else {
        if (isDark) Brush.verticalGradient(listOf(Color(0xFF362E40), Color(0xFF2F2738)))
        else Brush.verticalGradient(listOf(Color.White, Color(0xFFF8F4FC)))
    }
    val fg = if (active) t.inkPlum else t.inkSecondary

    Row(
        modifier = Modifier
            .height(31.dp)
            .clip(shape)
            .background(if (active && !isDark) Color(0x70B084CE) else Color(0x36B69ECC))
            .padding(bottom = 2.dp)
            .clip(shape)
            .background(bg)
            .border(1.1.dp, if (active) Color.White.copy(alpha = if (isDark) 0.22f else 0.90f) else t.cardBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
        Text(
            text = label,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
private fun StopXRayCard(
    delivery: RouteDeliveryDto,
    isNext: Boolean,
    isExpanded: Boolean,
    canRemove: Boolean,
    isPrinterConfigured: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    onToggleExpand: () -> Unit,
    onPrintPackage: (OrderPackageDto) -> Unit,
    onPreviewPackage: (OrderPackageDto) -> Unit,
    onEditNote: () -> Unit,
    onDirections: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onRemove: () -> Unit
) {
    val isDelivered = delivery.status.equals("Delivered", ignoreCase = true)
    val isFailed = delivery.status.equals("NotDelivered", ignoreCase = true)
    val isUnpaidDelivered = !delivery.isTandaDelivery && isDelivered && delivery.balanceDue > 0.01
    val items = delivery.items.orEmpty()
    val payments = delivery.payments.orEmpty()
    val packages = delivery.packages.orEmpty()

    RegiTactileCard(
        isDark = isDark,
        cornerRadius = 24.dp,
        accentBorder = when {
            isFailed -> if (isDark) BabyPink.copy(alpha = 0.55f) else BabyPink.copy(alpha = 0.92f)
            isNext -> if (isDark) Mauve.copy(alpha = 0.52f) else Mauve.copy(alpha = 0.92f)
            else -> null
        },
        accentLip = if (isNext && !isDark) Color(0x6BB68AD6) else null,
        contentPadding = PaddingValues(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(animationSpec = tween(230, easing = FastOutSlowInEasing))
        ) {
            // ── Cabecera clicable de la parada ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 13.dp, vertical = 12.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Mini cojín 3D de número / estado
                val (numTop, numBottom, numInk, numLip) = when {
                    isDelivered -> listOf(Color(0xFFDCF8E8), Color(0xFFB5EBD0), Color(0xFF1D4434), Color(0x7572C096))
                    isFailed -> listOf(Color(0xFFFFD4E7), BabyPink, Color(0xFF9D3458), Color(0x7ACC6C96))
                    isNext -> listOf(Color(0xFFFFD4E9), Mauve, Color(0xFF5B326C), Color(0x7FCA8AC6))
                    else -> listOf(Color(0xFFD7EFFE), IcyBlue, Color(0xFF23536D), Color(0x7572B2D6))
                }
                Box(
                    modifier = Modifier
                        .size(width = 38.dp, height = 40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(numLip)
                        .padding(bottom = 2.5.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(Brush.linearGradient(listOf(numTop, numBottom)))
                        .border(1.dp, Color.White.copy(alpha = 0.86f), RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isDelivered) {
                        Icon(Icons.Rounded.Check, contentDescription = "Entregado", tint = numInk, modifier = Modifier.size(18.dp))
                    } else {
                        Text(
                            text = if (isFailed) "!" else delivery.sortOrder.toString(),
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = numInk
                        )
                    }
                }

                // Centro: Nombre + tags + dirección + teaser (oculto al expandir)
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = delivery.clientName,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = t.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (delivery.clientTag?.equals("VIP", ignoreCase = true) == true) {
                            MiniClientBadge("VIP", LemonChiffon, Color(0xFF75581B), isDark)
                        }
                        if (delivery.isTandaDelivery) {
                            MiniClientBadge("Tanda", Mauve, t.inkPlum, isDark)
                        }
                        if (delivery.consolidationId != null) {
                            MiniClientBadge("Bolsa", IcyBlue, t.inkBlue, isDark)
                        }
                    }

                    Text(
                        text = stopDisplayAddress(delivery),
                        fontFamily = Poppins,
                        fontSize = 11.5.sp,
                        color = t.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (!isExpanded) {
                        Spacer(Modifier.height(5.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(t.wellBg)
                                .padding(horizontal = 8.dp, vertical = 3.5.dp)
                        ) {
                            Text(
                                text = stopItemsTeaser(delivery),
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = if (isDark) Color(0xFFD6CAE2) else Color(0xFF5B486B),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Derecha: Pill de cobro compacto + chevron Rayos-X
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    val (payLabel, payBg, payFg) = when {
                        delivery.isTandaDelivery -> Triple("Tanda", Mauve.copy(alpha = if (isDark) 0.24f else 0.54f), t.inkPlum)
                        isFailed -> Triple("Incidencia", BabyPink.copy(alpha = if (isDark) 0.24f else 0.36f), t.inkRose)
                        isUnpaidDelivered -> Triple("Sin pago", BabyPink.copy(alpha = if (isDark) 0.24f else 0.36f), t.inkRose)
                        delivery.balanceDue > 0.01 -> Triple(formatShortMoney(delivery.balanceDue), LemonChiffon.copy(alpha = if (isDark) 0.22f else 0.92f), t.inkAmber)
                        else -> Triple("Pagado", FrostedMint.copy(alpha = if (isDark) 0.22f else 0.85f), t.inkMint)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(payBg)
                            .padding(horizontal = 8.dp, vertical = 3.5.dp)
                    ) {
                        Text(
                            text = payLabel,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = payFg,
                            maxLines = 1
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (isExpanded) "Cerrar" else "Ver",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = t.inkMuted
                        )
                        Icon(
                            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = t.inkMuted,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            // ── Cajón Rayos-X desplegable (artículos, pagos, bolsas QR, notas, acciones) ──
            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn(tween(170)) + expandVertically(tween(220)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(170))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 13.dp, end = 13.dp, bottom = 13.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    // Motivo de incidencia si falló
                    if (isFailed && !delivery.failureReason.isNullOrBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isDark) BabyPink.copy(alpha = 0.20f) else BabyPink.copy(alpha = 0.28f))
                                .padding(horizontal = 11.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = t.inkRose, modifier = Modifier.size(17.dp))
                            Text(
                                text = "Incidencia: ${delivery.failureReason}",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                color = t.inkRose
                            )
                        }
                    }

                    // 1. Manifiesto de Productos o Detalle de Tanda
                    RegiCarvedWell(isDark = isDark, cornerRadius = 16.dp, contentPadding = PaddingValues(11.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (delivery.isTandaDelivery) "DETALLE DE TANDA" else "CONTENIDO DEL PEDIDO",
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.5.sp,
                                    color = t.inkSecondary
                                )
                                if (!delivery.isTandaDelivery && delivery.orderId != null) {
                                    Text(
                                        text = "Pedido #${delivery.orderId}",
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = t.inkPlum
                                    )
                                }
                            }

                            if (delivery.isTandaDelivery) {
                                Text(
                                    text = delivery.tandaProductName ?: delivery.tandaName ?: "Entrega de tanda",
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = t.ink
                                )
                                val tandaMeta = buildList {
                                    delivery.tandaName?.takeIf(String::isNotBlank)?.let { add(it) }
                                    delivery.tandaVariant?.takeIf(String::isNotBlank)?.let { add("Variante: $it") }
                                    if (delivery.tandaWeek != null && delivery.tandaTotalWeeks != null) {
                                        add("Semana ${delivery.tandaWeek} de ${delivery.tandaTotalWeeks}")
                                    }
                                }.joinToString(" · ")
                                if (tandaMeta.isNotBlank()) {
                                    Text(
                                        text = tandaMeta,
                                        fontFamily = Poppins,
                                        fontSize = 11.5.sp,
                                        color = t.inkSecondary
                                    )
                                }
                            } else if (items.isEmpty()) {
                                Text(
                                    text = "Sin artículos desglosados en este pedido.",
                                    fontFamily = Poppins,
                                    fontSize = 11.5.sp,
                                    color = t.inkMuted
                                )
                            } else {
                                items.forEach { item ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(7.dp))
                                                .background(if (isDark) Color(0xFF3A3147) else Color.White)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "${item.quantity}×",
                                                fontFamily = Poppins,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = t.inkPlum
                                            )
                                        }
                                        Text(
                                            text = item.productName,
                                            fontFamily = Poppins,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            color = t.ink,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = formatShortMoney(item.lineTotal),
                                            fontFamily = Poppins,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = t.inkSecondary
                                        )
                                    }
                                }
                            }

                            // Resumen de pagos del pedido
                            if (!delivery.isTandaDelivery) {
                                HorizontalDivider(color = t.divider, modifier = Modifier.padding(vertical = 2.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Total ${formatShortMoney(delivery.total)} · Pagado ${formatShortMoney(delivery.amountPaid)}",
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.sp,
                                        color = t.inkSecondary
                                    )
                                    Text(
                                        text = if (delivery.balanceDue > 0.01) {
                                            "Debe ${formatShortMoney(delivery.balanceDue)}"
                                        } else {
                                            "Liquidado"
                                        },
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = if (delivery.balanceDue > 0.01) t.inkAmber else t.inkMint
                                    )
                                }
                                if (payments.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        payments.forEach { p ->
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isDark) FrostedMint.copy(alpha = 0.16f) else FrostedMint.copy(alpha = 0.65f))
                                                    .padding(horizontal = 7.dp, vertical = 2.5.dp)
                                            ) {
                                                Text(
                                                    text = "${p.method}: ${formatShortMoney(p.amount)}",
                                                    fontFamily = Poppins,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp,
                                                    color = t.inkMint
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Bolsas QR + Impresión directa individual (AIYIN E40 Pro)
                    if (packages.isNotEmpty()) {
                        RegiCarvedWell(isDark = isDark, cornerRadius = 15.dp, contentPadding = PaddingValues(10.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "BOLSAS QR (${packages.size})",
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.5.sp,
                                        color = t.inkSecondary
                                    )
                                    Text(
                                        text = if (isPrinterConfigured) "Toca para imprimir en E40" else "Toca para vista previa",
                                        fontFamily = Poppins,
                                        fontSize = 10.sp,
                                        color = t.inkPlum
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    packages.forEach { pkg ->
                                        val statusTxt = when {
                                            pkg.status.equals("Delivered", true) -> "Entregada"
                                            pkg.status.equals("Loaded", true) -> "Cargada"
                                            else -> "Pendiente"
                                        }
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(11.dp))
                                                .background(if (isDark) Color(0xFF393046) else Color.White)
                                                .border(1.dp, t.wellBorder, RoundedCornerShape(11.dp))
                                                .clickable {
                                                    if (isPrinterConfigured) onPrintPackage(pkg) else onPreviewPackage(pkg)
                                                }
                                                .padding(horizontal = 9.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(Icons.Rounded.QrCode2, contentDescription = null, tint = t.inkPlum, modifier = Modifier.size(15.dp))
                                            Text(
                                                text = "Bolsa #${pkg.packageNumber} · $statusTxt",
                                                fontFamily = Poppins,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.5.sp,
                                                color = t.ink
                                            )
                                            Icon(Icons.Rounded.Print, contentDescription = null, tint = t.inkBlue, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Instrucciones de entrega & Notas editables
                    RegiCarvedWell(isDark = isDark, cornerRadius = 15.dp, contentPadding = PaddingValues(10.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "INSTRUCCIONES Y NOTA",
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.5.sp,
                                    color = t.inkSecondary
                                )
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isDark) Mauve.copy(alpha = 0.22f) else Mauve.copy(alpha = 0.45f))
                                        .clickable(onClick = onEditNote)
                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.EditNote, contentDescription = null, tint = t.inkPlum, modifier = Modifier.size(13.dp))
                                    Text(
                                        text = if (delivery.notes.isNullOrBlank()) "Agregar nota" else "Editar nota",
                                        fontFamily = Poppins,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = t.inkPlum
                                    )
                                }
                            }
                            if (!delivery.deliveryInstructions.isNullOrBlank()) {
                                Text(
                                    text = "Indicaciones: ${delivery.deliveryInstructions}",
                                    fontFamily = Poppins,
                                    fontSize = 11.5.sp,
                                    color = t.ink
                                )
                            }
                            Text(
                                text = delivery.notes?.takeIf(String::isNotBlank)
                                    ?: "Sin nota interna para el repartidor.",
                                fontFamily = Poppins,
                                fontWeight = if (delivery.notes.isNullOrBlank()) FontWeight.Normal else FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                color = if (delivery.notes.isNullOrBlank()) t.inkMuted else t.inkPlum
                            )
                        }
                    }

                    // 4. Botones táctiles rápidos: Mapa, Llamar, WhatsApp, Quitar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        StopActionChip(
                            icon = Icons.Rounded.Navigation,
                            label = "Mapa",
                            tone = RegiPastelTone.BLUE,
                            isDark = isDark,
                            modifier = Modifier.weight(1f),
                            onClick = onDirections
                        )
                        if (!delivery.clientPhone.isNullOrBlank()) {
                            StopActionChip(
                                icon = Icons.Rounded.Call,
                                label = "Llamar",
                                tone = RegiPastelTone.MINT,
                                isDark = isDark,
                                modifier = Modifier.weight(1f),
                                onClick = onCall
                            )
                            StopActionChip(
                                icon = Icons.AutoMirrored.Rounded.Chat,
                                label = "Whats",
                                tone = RegiPastelTone.MAUVE,
                                isDark = isDark,
                                modifier = Modifier.weight(1f),
                                onClick = onWhatsApp
                            )
                        }
                        if (canRemove) {
                            StopActionChip(
                                icon = Icons.Rounded.DeleteOutline,
                                label = "Quitar",
                                tone = RegiPastelTone.PINK,
                                isDark = isDark,
                                modifier = Modifier.weight(0.95f),
                                onClick = onRemove
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniClientBadge(
    text: String,
    pastel: Color,
    ink: Color,
    isDark: Boolean
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(pastel.copy(alpha = if (isDark) 0.24f else 0.72f))
            .padding(horizontal = 6.dp, vertical = 1.5.dp)
    ) {
        Text(
            text = text,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 9.5.sp,
            color = if (isDark) pastel else ink,
            maxLines = 1
        )
    }
}

@Composable
private fun StopActionChip(
    icon: ImageVector,
    label: String,
    tone: RegiPastelTone,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val ink = when (tone) {
        RegiPastelTone.MINT -> if (isDark) Color(0xFF1A3F2F) else Color(0xFF1D4434)
        RegiPastelTone.BLUE -> if (isDark) Color(0xFFDDF4FF) else Color(0xFF23536D)
        RegiPastelTone.MAUVE -> if (isDark) Color(0xFFF3E2FF) else Color(0xFF5B326C)
        RegiPastelTone.PINK -> if (isDark) Color(0xFFFFD8EA) else Color(0xFF82254B)
        else -> Color(0xFF342A3D)
    }
    RegiPastelTile(
        tone = tone,
        isDark = isDark,
        onClick = onClick,
        modifier = modifier,
        cornerRadius = 13.dp,
        lipDepth = 2.5.dp,
        contentPadding = PaddingValues(vertical = 8.dp, horizontal = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = ink, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = ink,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FinancialTransparencySheet(
    route: RouteListDto,
    isDark: Boolean,
    t: RegiTactilePalette,
    onDismiss: () -> Unit,
    onOpenSummary: () -> Unit,
    onOpenCashFund: () -> Unit
) {
    val expectedDue = remember(route) { adminExpectedCollection(route) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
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
            Text(
                text = "Transparencia financiera",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = t.ink
            )
            Text(
                text = "${route.displayName} · Conciliación en vivo",
                fontFamily = Poppins,
                fontSize = 12.sp,
                color = t.inkSecondary
            )

            RegiCarvedWell(isDark = isDark, cornerRadius = 18.dp, contentPadding = PaddingValues(13.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FinRow("Fondo inicial (caja chica)", formatShortMoney(route.resolvedInitialCash), t.inkPlum, t)
                    FinRow("Cobrado en efectivo", formatShortMoney(route.resolvedCashCollected), t.inkMint, t)
                    FinRow("Transferencias / depósitos", formatShortMoney(route.resolvedTransferCollected), t.inkBlue, t)
                    FinRow("Gastos de ruta", "-${formatShortMoney(route.resolvedExpensesTotal)}", t.inkRose, t)
                    HorizontalDivider(color = t.divider)
                    FinRow("Efectivo esperado en mano", formatShortMoney(route.expectedCashInHand), t.ink, t, bold = true)
                    FinRow("Saldo aún por cobrar", formatShortMoney(expectedDue), t.inkAmber, t, bold = true)
                }
            }

            if (route.safeExpenses.isNotEmpty()) {
                Text(
                    text = "GASTOS REGISTRADOS (${route.safeExpenses.size})",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    letterSpacing = 0.5.sp,
                    color = t.inkMuted
                )
                route.safeExpenses.take(4).forEach { exp ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${exp.expenseType}${exp.notes?.takeIf(String::isNotBlank)?.let { " · $it" } ?: ""}",
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                            color = t.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "-${formatShortMoney(exp.amount)}",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = t.inkRose
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RegiCompactBubbleButton(
                    text = "Caja chica",
                    icon = Icons.Rounded.AccountBalanceWallet,
                    tone = RegiPastelTone.LEMON,
                    isDark = isDark,
                    height = 48.dp,
                    onClick = onOpenCashFund,
                    modifier = Modifier.weight(0.85f)
                )
                RegiCompactBubbleButton(
                    text = "Abrir corte",
                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                    tone = RegiPastelTone.MINT,
                    isDark = isDark,
                    height = 48.dp,
                    onClick = onOpenSummary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun FinRow(
    label: String,
    value: String,
    valueColor: Color,
    t: RegiTactilePalette,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = Poppins,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            fontSize = if (bold) 13.sp else 12.sp,
            color = if (bold) t.ink else t.inkSecondary
        )
        Text(
            text = value,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = if (bold) 14.5.sp else 13.sp,
            color = valueColor
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LabelsPrintBottomSheet(
    route: RouteListDto,
    uiState: AdminRouteUiState,
    legacyPalette: com.example.regibazarapp.ui.theme.RegiBazar2026Palette,
    isDark: Boolean,
    t: RegiTactilePalette,
    onDismiss: () -> Unit,
    onPrintAll: () -> Unit,
    onRetryFailed: () -> Unit,
    onConfigurePrinter: () -> Unit
) {
    val packageCount = remember(route) {
        route.deliveries.sumOf { it.packages.orEmpty().size }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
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
            Text(
                text = "Etiquetas térmicas · AIYIN E40 Pro",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = t.ink
            )
            if (packageCount == 0) {
                RegiCarvedWell(isDark = isDark) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Esta ruta aún no tiene bolsas QR generadas.",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = t.ink
                        )
                        Text(
                            text = "Puedes configurar tu impresora Bluetooth aquí para tenerla lista cuando se generen las bolsas.",
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                            color = t.inkSecondary
                        )
                    }
                }
                RegiCompactBubbleButton(
                    text = if (uiState.directPrinterSettings.isConfigured) {
                        "Cambiar (${uiState.directPrinterSettings.deviceName ?: "E40"})"
                    } else {
                        "Configurar impresora Bluetooth"
                    },
                    icon = Icons.Rounded.Print,
                    tone = RegiPastelTone.MAUVE,
                    isDark = isDark,
                    onClick = onConfigurePrinter
                )
            } else {
                DirectPackageLabelPrintCard(
                    packageCount = packageCount,
                    settings = uiState.directPrinterSettings,
                    queue = uiState.directPrintQueue,
                    isPrinting = uiState.isDirectPrintRunning,
                    palette = legacyPalette,
                    onPrintAll = onPrintAll,
                    onRetryFailed = onRetryFailed,
                    onConfigurePrinter = onConfigurePrinter
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RouteDetailOptionsSheet(
    route: RouteListDto,
    isDark: Boolean,
    t: RegiTactilePalette,
    onDismiss: () -> Unit,
    onRename: () -> Unit,
    onShare: () -> Unit,
    onOpenSummary: () -> Unit,
    onLiquidate: () -> Unit,
    onDelete: () -> Unit
) {
    val isClosed = route.status.equals("Completed", true) || route.status.equals("Canceled", true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = t.sheetTop,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = route.displayName,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = t.ink
            )
            SheetActionItem(
                icon = Icons.Rounded.DriveFileRenameOutline,
                title = "Renombrar ruta",
                subtitle = "Cambia el título visible de la ruta",
                tone = RegiPastelTone.MAUVE,
                isDark = isDark,
                t = t,
                onClick = onRename
            )
            SheetActionItem(
                icon = Icons.Rounded.Share,
                title = "Compartir enlace de repartidor",
                subtitle = "Enviar link por WhatsApp o mensaje",
                tone = RegiPastelTone.BLUE,
                isDark = isDark,
                t = t,
                onClick = onShare
            )
            SheetActionItem(
                icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                title = "Corte y resumen completo",
                subtitle = "Conciliación de efectivo y reporte",
                tone = RegiPastelTone.MINT,
                isDark = isDark,
                t = t,
                onClick = onOpenSummary
            )
            if (!isClosed) {
                SheetActionItem(
                    icon = Icons.Rounded.CheckCircle,
                    title = "Liquidar ruta",
                    subtitle = "Cerrar entregas y marcar como completada",
                    tone = RegiPastelTone.LEMON,
                    isDark = isDark,
                    t = t,
                    onClick = onLiquidate
                )
            }
            SheetActionItem(
                icon = Icons.Rounded.DeleteOutline,
                title = "Eliminar ruta",
                subtitle = "Devuelve los pedidos pendientes al tablero",
                tone = RegiPastelTone.PINK,
                isDark = isDark,
                t = t,
                onClick = onDelete
            )
        }
    }
}

@Composable
private fun RenameAdminRouteDialog(
    route: RouteListDto,
    t: RegiTactilePalette,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember(route.id) { mutableStateOf(route.name ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Renombrar ruta #${route.id}", fontFamily = Poppins, fontWeight = FontWeight.Bold, color = t.ink)
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 100) name = it },
                singleLine = true,
                label = { Text("Nombre", fontFamily = Poppins) },
                placeholder = { Text("Ej. Ruta Norte · Mañana", fontFamily = Poppins) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name) },
                enabled = name.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4BB583), contentColor = Color.White)
            ) {
                Text("Guardar", fontFamily = Poppins, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", fontFamily = Poppins, color = t.inkSecondary)
            }
        },
        containerColor = t.sheetTop,
        shape = RoundedCornerShape(26.dp)
    )
}

@Composable
private fun EditDeliveryNoteDialog(
    delivery: RouteDeliveryDto,
    t: RegiTactilePalette,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember(delivery.deliveryId) { mutableStateOf(delivery.notes ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Nota para ${delivery.clientName}", fontFamily = Poppins, fontWeight = FontWeight.Bold, color = t.ink)
        },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { if (it.length <= 500) text = it },
                minLines = 3,
                maxLines = 5,
                label = { Text("Nota visible para el repartidor", fontFamily = Poppins) },
                placeholder = { Text("Ej. Tocar timbre negro, lleva cambio de $500…", fontFamily = Poppins) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(text) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4BB583), contentColor = Color.White)
            ) {
                Text("Guardar nota", fontFamily = Poppins, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", fontFamily = Poppins, color = t.inkSecondary)
            }
        },
        containerColor = t.sheetTop,
        shape = RoundedCornerShape(26.dp)
    )
}

@Composable
private fun DetailLoadingSkeleton(isDark: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
                .clip(RoundedCornerShape(25.dp))
                .background(if (isDark) Color(0xFF352D40) else Color(0xFFEFE8F6))
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(4) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(72.dp)
                        .clip(RoundedCornerShape(19.dp))
                        .background(if (isDark) Color(0xFF332B3E) else Color(0xFFF3EDF9))
                )
            }
        }
        repeat(4) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(if (isDark) Color(0xFF332B3E) else Color(0xFFF3EDF9))
            )
        }
    }
}

@Composable
private fun DetailErrorView(
    message: String,
    isDark: Boolean,
    t: RegiTactilePalette,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        RegiTactileCard(isDark = isDark, contentPadding = PaddingValues(20.dp)) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = t.inkRose, modifier = Modifier.size(38.dp))
                Text(
                    text = "No pude cargar el detalle",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = t.ink
                )
                Text(
                    text = message,
                    fontFamily = Poppins,
                    fontSize = 12.5.sp,
                    color = t.inkSecondary
                )
                RegiCompactBubbleButton(
                    text = "Reintentar",
                    icon = Icons.Rounded.Refresh,
                    tone = RegiPastelTone.MINT,
                    isDark = isDark,
                    onClick = onRetry
                )
            }
        }
    }
}

private fun shareRoute(context: Context, route: RouteListDto) {
    val text = route.driverLink
        ?: "https://regibazarapi.onrender.com/api/driver/${route.driverToken}"
    context.startActivity(
        Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "${route.displayName}\n$text")
            },
            "Compartir ruta"
        )
    )
}

private fun openPhoneDialer(context: Context, phone: String) {
    context.startActivity(Intent(Intent.ACTION_DIAL, "tel:$phone".toUri()))
}

private fun openWhatsApp(context: Context, phone: String, clientName: String) {
    val digits = phone.filter(Char::isDigit)
    val intl = if (digits.length == 10) "52$digits" else digits
    val msg = Uri.encode("Hola $clientName, te contactamos de Regi Bazar respecto a tu entrega.")
    val intent = Intent(Intent.ACTION_VIEW, "https://wa.me/$intl?text=$msg".toUri())
    runCatching { context.startActivity(intent) }
}

private fun openDirections(context: Context, delivery: RouteDeliveryDto) {
    val destination = if (delivery.latitude != null && delivery.longitude != null) {
        "${delivery.latitude},${delivery.longitude}"
    } else {
        delivery.displayAddress ?: delivery.clientName
    }
    val encodedDestination = Uri.encode(destination)
    val googleMapsIntent = Intent(
        Intent.ACTION_VIEW,
        "google.navigation:q=$encodedDestination".toUri()
    ).setPackage("com.google.android.apps.maps")

    runCatching {
        context.startActivity(googleMapsIntent)
    }.getOrElse {
        context.startActivity(
            Intent(
                Intent.ACTION_VIEW,
                "geo:0,0?q=$encodedDestination".toUri()
            )
        )
    }
}
