package com.example.regibazarapp.ui.screens.routes

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.EditRoad
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.regibazarapp.data.models.CamiAlertDto
import com.example.regibazarapp.data.models.CommonProductDto
import com.example.regibazarapp.data.models.RouteDeliveryDto
import com.example.regibazarapp.data.models.RouteListDto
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
import com.example.regibazarapp.ui.components.RegiTactileSearchBar
import com.example.regibazarapp.ui.components.rememberRegiTactilePalette
import com.example.regibazarapp.ui.components.softColoredShadow
import com.example.regibazarapp.ui.theme.BabyPink
import com.example.regibazarapp.ui.theme.FrostedMint
import com.example.regibazarapp.ui.theme.IcyBlue
import com.example.regibazarapp.ui.theme.LemonChiffon
import com.example.regibazarapp.ui.theme.LocalThemeController
import com.example.regibazarapp.ui.theme.Mauve
import com.example.regibazarapp.ui.theme.Poppins
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutesListScreen(
    onManageRoute: (routeId: Int) -> Unit,
    onOpenDriver: (driverToken: String) -> Unit,
    onCreateRoute: () -> Unit,
    onOpenInventory: () -> Unit,
    onLogout: () -> Unit,
    onEditRoute: (routeId: Int) -> Unit = onManageRoute,
    onOpenSummary: (driverToken: String) -> Unit = onOpenDriver,
    onOpenChat: (driverToken: String) -> Unit = onOpenDriver,
    viewModel: RoutesListViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val themeController = LocalThemeController.current
    val isDark = themeController.isDark
    val t = rememberRegiTactilePalette(isDark)
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTabName by rememberSaveable { mutableStateOf(RoutesListTab.PENDING.name) }
    var quickFilterName by rememberSaveable { mutableStateOf(RoutesQuickFilter.ALL.name) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var isSearchVisible by rememberSaveable { mutableStateOf(false) }
    var expandedRouteIds by remember { mutableStateOf(setOf<Int>()) }

    var quickActionRoute by remember { mutableStateOf<RouteListDto?>(null) }
    var renameTargetRoute by remember { mutableStateOf<RouteListDto?>(null) }
    var deleteTargetRoute by remember { mutableStateOf<RouteListDto?>(null) }
    var showActivitySheet by remember { mutableStateOf(false) }
    var showOptionsSheet by remember { mutableStateOf(false) }

    val selectedTab = RoutesListTab.valueOf(selectedTabName)
    val selectedFilter = RoutesQuickFilter.valueOf(quickFilterName)

    val pulse = remember(uiState.routes, uiState.overview) {
        computeRoutesOperationalPulse(uiState.routes, uiState.overview)
    }
    val visibleRoutes = remember(uiState.routes, searchQuery, selectedTab, selectedFilter) {
        routesForTabAndFilter(uiState.routes, searchQuery, selectedTab, selectedFilter)
    }

    LaunchedEffect(uiState.actionMessage) {
        val msg = uiState.actionMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionMessage()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Fondo aurora 5 colores edge-to-edge
        RegiScreenAuroraBackdrop(isDark = isDark)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // ── Header táctil ──
            RoutesListHeader(
                pulse = pulse,
                selectedTab = selectedTab,
                alertsCount = uiState.camiAlerts.size,
                isOffline = uiState.isOffline,
                isSearchVisible = isSearchVisible,
                isDark = isDark,
                t = t,
                onSearchToggle = {
                    isSearchVisible = !isSearchVisible
                    if (!isSearchVisible) searchQuery = ""
                },
                onOpenActivity = { showActivitySheet = true },
                onOpenOptions = { showOptionsSheet = true }
            )

            // ── Buscador expandible Soft Neumorphism ──
            AnimatedVisibility(
                visible = isSearchVisible,
                enter = fadeIn(tween(150)) + expandVertically(tween(200)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(170))
            ) {
                RegiTactileSearchBar(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "Buscar ruta, #id, clienta o producto…",
                    isDark = isDark,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            if (uiState.isMutating) {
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

            PullToRefreshBox(
                isRefreshing = uiState.isRefreshing,
                onRefresh = { viewModel.loadRoutes(showLoading = false) },
                modifier = Modifier.fillMaxSize()
            ) {
                when {
                    uiState.isLoading -> RoutesLoadingSkeleton(isDark = isDark)

                    uiState.error != null && uiState.routes.isEmpty() -> {
                        RoutesErrorCard(
                            message = uiState.error.orEmpty(),
                            isDark = isDark,
                            t = t,
                            onRetry = { viewModel.loadRoutes() }
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 6.dp,
                                bottom = 112.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Aviso offline si aplica
                            if (!uiState.notice.isNullOrBlank()) {
                                item(key = "offline-notice") {
                                    OfflineNoticeBanner(
                                        text = uiState.notice.orEmpty(),
                                        isDark = isDark,
                                        t = t
                                    )
                                }
                            }

                            // 1. Bento Pulso Operativo adaptativo (2 tarjetas compactas)
                            item(key = "bento-pulse") {
                                OperationalPulseBento(
                                    pulse = pulse,
                                    selectedTab = selectedTab,
                                    isDark = isDark,
                                    t = t,
                                    onCreateRoute = onCreateRoute,
                                    onFilterUnsettled = {
                                        quickFilterName = RoutesQuickFilter.UNSETTLED.name
                                    }
                                )
                            }

                            // 2. Control segmentado tallado Pendientes / Completadas
                            item(key = "segmented-tabs") {
                                TactileRoutesSegmentedControl(
                                    selectedTab = selectedTab,
                                    pendingCount = pulse.pendingRoutesCount,
                                    completedCount = pulse.completedRoutesCount,
                                    isDark = isDark,
                                    t = t,
                                    onSelect = { tab ->
                                        selectedTabName = tab.name
                                        quickFilterName = RoutesQuickFilter.ALL.name
                                    }
                                )
                            }

                            // 3. Tira de filtros rápidos contextuales
                            item(key = "quick-filters") {
                                QuickFilterStrip(
                                    selectedTab = selectedTab,
                                    selectedFilter = selectedFilter,
                                    isDark = isDark,
                                    onSelect = { quickFilterName = it.name }
                                )
                            }

                            // 4. Tarjetas de rutas o estado vacío
                            if (visibleRoutes.isEmpty()) {
                                item(key = "empty-routes") {
                                    RoutesEmptyStateCard(
                                        hasAnyRoutes = uiState.routes.isNotEmpty(),
                                        hasFilters = searchQuery.isNotBlank() || selectedFilter != RoutesQuickFilter.ALL,
                                        selectedTab = selectedTab,
                                        isDark = isDark,
                                        t = t,
                                        onClearFilters = {
                                            searchQuery = ""
                                            quickFilterName = RoutesQuickFilter.ALL.name
                                        },
                                        onCreateRoute = onCreateRoute
                                    )
                                }
                            } else {
                                items(
                                    items = visibleRoutes,
                                    key = { it.id }
                                ) { route ->
                                    val isExpanded = route.id in expandedRouteIds
                                    RouteTactileCard(
                                        route = route,
                                        isExpanded = isExpanded,
                                        isDark = isDark,
                                        t = t,
                                        onToggleExpand = {
                                            expandedRouteIds = if (isExpanded) {
                                                expandedRouteIds - route.id
                                            } else {
                                                expandedRouteIds + route.id
                                            }
                                        },
                                        onManage = { onManageRoute(route.id) },
                                        onOpenDriver = { onOpenDriver(route.driverToken) },
                                        onOpenSummary = { onOpenSummary(route.driverToken) },
                                        onOpenChat = { onOpenChat(route.driverToken) },
                                        onOpenQuickActions = { quickActionRoute = route }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ── FAB burbuja 3D flotante «+ Nueva ruta» ──
        val readyBadge = pulse.readyOrdersCount?.takeIf { it > 0 }?.toString()
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 16.dp, bottom = 16.dp)
                .widthIn(min = 166.dp, max = 220.dp)
        ) {
            RegiCompactBubbleButton(
                text = "Nueva ruta",
                icon = Icons.Rounded.Add,
                badgeText = readyBadge,
                tone = RegiPastelTone.MINT,
                isDark = isDark,
                height = 52.dp,
                cornerRadius = 21.dp,
                onClick = onCreateRoute
            )
        }

        // ── Snackbar superior-inferior limpio ──
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 82.dp)
        )
    }

    // ── Sheet 1: Acciones rápidas por ruta ──
    quickActionRoute?.let { route ->
        RouteQuickActionsSheet(
            route = route,
            isDark = isDark,
            t = t,
            onDismiss = { quickActionRoute = null },
            onRename = {
                quickActionRoute = null
                renameTargetRoute = route
            },
            onShare = {
                quickActionRoute = null
                shareRouteLink(context, route)
            },
            onEditStops = {
                quickActionRoute = null
                onEditRoute(route.id)
            },
            onOptimize = {
                quickActionRoute = null
                viewModel.optimizeRoute(route.id)
            },
            onOpenSummary = {
                quickActionRoute = null
                onOpenSummary(route.driverToken)
            },
            onDelete = {
                quickActionRoute = null
                deleteTargetRoute = route
            }
        )
    }

    // ── Sheet 2: Actividad C.A.M.I. ──
    if (showActivitySheet) {
        CamiActivitySheet(
            alerts = uiState.camiAlerts,
            commonProducts = uiState.commonProducts,
            isOffline = uiState.isOffline,
            isDark = isDark,
            t = t,
            onDismiss = { showActivitySheet = false }
        )
    }

    // ── Sheet 3: Opciones & Cuenta ──
    if (showOptionsSheet) {
        RoutesOptionsSheet(
            isDark = isDark,
            t = t,
            onDismiss = { showOptionsSheet = false },
            onToggleTheme = {
                themeController.toggle()
            },
            onRefresh = {
                showOptionsSheet = false
                viewModel.loadRoutes(showLoading = false)
            },
            onOpenInventory = {
                showOptionsSheet = false
                onOpenInventory()
            },
            onLogout = {
                showOptionsSheet = false
                viewModel.logout()
                onLogout()
            }
        )
    }

    // ── Diálogo: Renombrar ruta ──
    renameTargetRoute?.let { route ->
        RenameRouteDialog(
            route = route,
            t = t,
            onDismiss = { renameTargetRoute = null },
            onConfirm = { newName ->
                renameTargetRoute = null
                viewModel.renameRoute(route.id, newName)
            }
        )
    }

    // ── Diálogo: Confirmar eliminar ruta ──
    deleteTargetRoute?.let { route ->
        AlertDialog(
            onDismissRequest = { deleteTargetRoute = null },
            icon = {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    tint = t.inkRose
                )
            },
            title = {
                Text(
                    "Eliminar ${route.displayName}",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    color = t.ink
                )
            },
            text = {
                Text(
                    "Los pedidos pendientes volverán al tablero disponibles para otra ruta. Esta acción no se puede deshacer.",
                    fontFamily = Poppins,
                    fontSize = 13.sp,
                    color = t.inkSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = route.id
                        deleteTargetRoute = null
                        viewModel.deleteRoute(id)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD94A7B),
                        contentColor = Color.White
                    )
                ) {
                    Text("Eliminar", fontFamily = Poppins, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTargetRoute = null }) {
                    Text("Cancelar", fontFamily = Poppins, color = t.inkSecondary)
                }
            },
            containerColor = t.sheetTop,
            shape = RoundedCornerShape(26.dp)
        )
    }
}

@Composable
private fun RoutesListHeader(
    pulse: RoutesOperationalPulse,
    selectedTab: RoutesListTab,
    alertsCount: Int,
    isOffline: Boolean,
    isSearchVisible: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    onSearchToggle: () -> Unit,
    onOpenActivity: () -> Unit,
    onOpenOptions: () -> Unit
) {
    val subtitle = when (selectedTab) {
        RoutesListTab.PENDING -> when {
            pulse.activeRoutesCount > 0 ->
                "${pulse.activeRoutesCount} en curso · ${pulse.stopsRemaining} paradas por cerrar"
            pulse.pendingRoutesCount > 0 ->
                "${pulse.pendingRoutesCount} lista(s) para salir"
            else -> "Sin rutas pendientes hoy"
        }
        RoutesListTab.COMPLETED ->
            "${pulse.completedRoutesCount} ruta(s) en historial"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Rutas",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                lineHeight = 30.sp,
                letterSpacing = (-0.5).sp,
                color = t.ink
            )
            Text(
                text = subtitle,
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = t.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RegiTactileIconButton(
                icon = if (isSearchVisible) Icons.Rounded.Close else Icons.Rounded.Search,
                contentDescription = if (isSearchVisible) "Cerrar búsqueda" else "Buscar rutas",
                isDark = isDark,
                isActive = isSearchVisible,
                onClick = onSearchToggle
            )
            RegiTactileIconButton(
                icon = Icons.Rounded.NotificationsNone,
                contentDescription = "Alertas y actividad C.A.M.I.",
                isDark = isDark,
                badgeCount = alertsCount,
                showAlertDot = isOffline && alertsCount == 0,
                onClick = onOpenActivity
            )
            RegiTactileIconButton(
                icon = Icons.Rounded.MoreVert,
                contentDescription = "Opciones y cuenta",
                isDark = isDark,
                onClick = onOpenOptions
            )
        }
    }
}

@Composable
private fun OperationalPulseBento(
    pulse: RoutesOperationalPulse,
    selectedTab: RoutesListTab,
    isDark: Boolean,
    t: RegiTactilePalette,
    onCreateRoute: () -> Unit,
    onFilterUnsettled: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (selectedTab == RoutesListTab.PENDING) {
            // Tile 1: Por cobrar en calle (IcyBlue)
            RegiPastelTile(
                tone = RegiPastelTone.BLUE,
                isDark = isDark,
                onClick = {},
                modifier = Modifier.weight(1f),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(horizontal = 13.dp, vertical = 12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "POR COBRAR",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp,
                        color = t.inkBlue.copy(alpha = 0.78f)
                    )
                    Text(
                        text = formatShortMoney(pulse.expectedToCollect),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = t.inkBlue,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${pulse.stopsRemaining} paradas pendientes",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = t.inkBlue.copy(alpha = 0.80f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Tile 2: Pedidos listos por asignar (si overview está disponible) o Cobrado hoy
            val hasReadyOrders = pulse.readyOrdersCount != null
            RegiPastelTile(
                tone = if (hasReadyOrders) RegiPastelTone.MAUVE else RegiPastelTone.MINT,
                isDark = isDark,
                onClick = if (hasReadyOrders) onCreateRoute else ({}),
                modifier = Modifier.weight(1f),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(horizontal = 13.dp, vertical = 12.dp)
            ) {
                val tileInk = if (hasReadyOrders) t.inkPlum else t.inkMint
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (hasReadyOrders) "POR ASIGNAR" else "COBRADO HOY",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp,
                        color = tileInk.copy(alpha = 0.78f)
                    )
                    Text(
                        text = if (hasReadyOrders) {
                            val totalReady = (pulse.readyOrdersCount ?: 0) + pulse.readyTandasCount
                            "$totalReady listo(s)"
                        } else {
                            formatShortMoney(pulse.collectedInPending)
                        },
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = tileInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (hasReadyOrders) {
                            if (pulse.readyOrdersWithoutCoords > 0) {
                                "${pulse.readyOrdersWithoutCoords} sin ubicación"
                            } else {
                                "Toca para armar ruta →"
                            }
                        } else {
                            "${pulse.stopsDelivered} entrega(s) cerradas"
                        },
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = tileInk.copy(alpha = 0.80f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        } else {
            // Historial: Tile 1 Cobrado total (Mint) + Tile 2 Cortes pendientes (Lemon)
            RegiPastelTile(
                tone = RegiPastelTone.MINT,
                isDark = isDark,
                onClick = {},
                modifier = Modifier.weight(1f),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(horizontal = 13.dp, vertical = 12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "COBRADO HISTORIAL",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp,
                        color = t.inkMint.copy(alpha = 0.78f)
                    )
                    Text(
                        text = formatShortMoney(pulse.collectedInCompleted),
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = t.inkMint,
                        maxLines = 1
                    )
                    Text(
                        text = "${pulse.completedRoutesCount} ruta(s) cerradas",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = t.inkMint.copy(alpha = 0.80f),
                        maxLines = 1
                    )
                }
            }

            RegiPastelTile(
                tone = RegiPastelTone.LEMON,
                isDark = isDark,
                onClick = onFilterUnsettled,
                modifier = Modifier.weight(1f),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(horizontal = 13.dp, vertical = 12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "SIN CORTE",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp,
                        color = t.inkAmber.copy(alpha = 0.78f)
                    )
                    Text(
                        text = "${pulse.unsettledCompletedCount} ruta(s)",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = t.inkAmber,
                        maxLines = 1
                    )
                    Text(
                        text = if (pulse.unsettledCompletedCount > 0) "Toca para filtrar" else "¡Todo cuadrado!",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = t.inkAmber.copy(alpha = 0.82f),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun TactileRoutesSegmentedControl(
    selectedTab: RoutesListTab,
    pendingCount: Int,
    completedCount: Int,
    isDark: Boolean,
    t: RegiTactilePalette,
    onSelect: (RoutesListTab) -> Unit
) {
    RegiCarvedWell(
        isDark = isDark,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(4.dp),
        modifier = Modifier.height(48.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val halfWidth = maxWidth / 2
            val indicatorOffset by animateDpAsState(
                targetValue = if (selectedTab == RoutesListTab.PENDING) 0.dp else halfWidth,
                animationSpec = spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessMediumLow),
                label = "routes-tab-slide"
            )

            // Cojín deslizante 3D
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(halfWidth)
                    .fillMaxHeight()
                    .softColoredShadow(
                        color = if (isDark) Color(0x40000000) else Color(0x248262A0),
                        cornerRadius = 14.dp,
                        blurRadius = 10.dp,
                        offsetY = 3.dp
                    )
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isDark) Color(0xFF473C56) else Color.White
                    )
                    .border(
                        width = 1.dp,
                        color = if (isDark) Color.White.copy(alpha = 0.14f) else Color.White,
                        shape = RoundedCornerShape(14.dp)
                    )
            )

            Row(modifier = Modifier.fillMaxSize()) {
                SegmentItem(
                    label = "Pendientes",
                    count = pendingCount,
                    selected = selectedTab == RoutesListTab.PENDING,
                    t = t,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelect(RoutesListTab.PENDING) }
                )
                SegmentItem(
                    label = "Completadas",
                    count = completedCount,
                    selected = selectedTab == RoutesListTab.COMPLETED,
                    t = t,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelect(RoutesListTab.COMPLETED) }
                )
            }
        }
    }
}

@Composable
private fun SegmentItem(
    label: String,
    count: Int,
    selected: Boolean,
    t: RegiTactilePalette,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = Poppins,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = 13.sp,
            color = if (selected) t.ink else t.inkSecondary
        )
        Spacer(Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(
                    if (selected) {
                        if (t.isDark) Mauve.copy(alpha = 0.25f) else Mauve.copy(alpha = 0.45f)
                    } else {
                        t.inkMuted.copy(alpha = 0.14f)
                    }
                )
                .padding(horizontal = 6.5.dp, vertical = 1.dp)
        ) {
            Text(
                text = count.toString(),
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                color = if (selected) t.inkPlum else t.inkSecondary
            )
        }
    }
}

@Composable
private fun QuickFilterStrip(
    selectedTab: RoutesListTab,
    selectedFilter: RoutesQuickFilter,
    isDark: Boolean,
    onSelect: (RoutesQuickFilter) -> Unit
) {
    val filters = remember(selectedTab) {
        if (selectedTab == RoutesListTab.PENDING) {
            listOf(
                RoutesQuickFilter.ALL to "Todas",
                RoutesQuickFilter.ACTIVE to "En curso",
                RoutesQuickFilter.PENDING_START to "Sin iniciar",
                RoutesQuickFilter.WITH_ALERTS to "Con alertas",
                RoutesQuickFilter.TANDAS to "Tandas"
            )
        } else {
            listOf(
                RoutesQuickFilter.ALL to "Todas",
                RoutesQuickFilter.UNSETTLED to "Sin corte",
                RoutesQuickFilter.SETTLED to "Cuadradas",
                RoutesQuickFilter.WITH_ALERTS to "Con alertas"
            )
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        filters.forEach { (filter, label) ->
            RegiTactileFilterPill(
                label = label,
                selected = selectedFilter == filter,
                isDark = isDark,
                tone = when (filter) {
                    RoutesQuickFilter.WITH_ALERTS -> RegiPastelTone.PINK
                    RoutesQuickFilter.UNSETTLED -> RegiPastelTone.LEMON
                    RoutesQuickFilter.TANDAS -> RegiPastelTone.MAUVE
                    else -> RegiPastelTone.BLUE
                },
                onClick = { onSelect(filter) }
            )
        }
    }
}

@Composable
private fun RouteTactileCard(
    route: RouteListDto,
    isExpanded: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    onToggleExpand: () -> Unit,
    onManage: () -> Unit,
    onOpenDriver: () -> Unit,
    onOpenSummary: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenQuickActions: () -> Unit
) {
    val isActive = route.status.equals("Active", ignoreCase = true)
    val isClosed = isRouteClosed(route)
    val expected = remember(route) { expectedRouteCollection(route) }
    val tags = remember(route) { routeTagTypes(route) }
    val nextStops = remember(route) { nextPendingDeliveries(route, limit = 3) }
    val total = route.totalCount.coerceAtLeast(1)
    val deliveredFrac = route.deliveredCount.toFloat() / total.toFloat()
    val failedFrac = route.failedCount.toFloat() / total.toFloat()
    val pct = ((route.deliveredCount * 100f) / total).toInt().coerceIn(0, 100)

    RegiTactileCard(
        isDark = isDark,
        cornerRadius = 25.dp,
        accentBorder = if (isActive) {
            if (isDark) Mauve.copy(alpha = 0.48f) else Mauve.copy(alpha = 0.90f)
        } else {
            null
        },
        accentLip = if (isActive && !isDark) Color(0x6BB68AD6) else null,
        contentPadding = PaddingValues(14.dp),
        onClick = onManage
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(animationSpec = tween(220, easing = FastOutSlowInEasing)),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // ── Fila 1: Título + #ID + botón acciones rápidas ⋮ ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = route.displayName,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                            color = t.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (route.name?.isNotBlank() == true) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(t.wellBg)
                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "#${route.id}",
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = t.inkSecondary
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    // Fila 2: Pill de estado (con live dot) + fecha + chat badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        RouteStatusPill(status = route.status, isDark = isDark, t = t)
                        Text(
                            text = formatRouteDateShort(route.createdAt),
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            color = t.inkSecondary,
                            maxLines = 1
                        )
                        if (route.resolvedChatCount > 0) {
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isDark) BabyPink.copy(alpha = 0.22f) else BabyPink.copy(alpha = 0.28f))
                                    .clickable(onClick = onOpenChat)
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.Chat,
                                    contentDescription = null,
                                    tint = t.inkRose,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "${route.resolvedChatCount}",
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = t.inkRose
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))

                RegiTactileIconButton(
                    icon = Icons.Rounded.MoreVert,
                    contentDescription = "Acciones rápidas",
                    isDark = isDark,
                    size = 38.dp,
                    onClick = onOpenQuickActions
                )
            }

            // ── Progreso de paradas ──
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${route.deliveredCount} de ${route.totalCount} entregadas · $pct%",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = t.ink
                    )
                    Text(
                        text = when {
                            route.failedCount > 0 -> "${route.failedCount} incidencia(s)"
                            route.pendingCount > 0 -> "${route.pendingCount} restantes"
                            else -> "Completa"
                        },
                        fontFamily = Poppins,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = if (route.failedCount > 0) t.inkRose else t.inkSecondary
                    )
                }
                RegiTactileProgressBar(
                    deliveredFraction = deliveredFrac,
                    failedFraction = failedFrac,
                    isDark = isDark
                )
            }

            // ── Pozo financiero tallado de 3 columnas ──
            RegiCarvedWell(
                isDark = isDark,
                cornerRadius = 17.dp,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 9.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isClosed) {
                        LedgerMiniCell(
                            label = "Por cobrar",
                            value = formatShortMoney(expected),
                            valueColor = t.inkAmber,
                            t = t,
                            modifier = Modifier.weight(1f)
                        )
                        LedgerMiniDivider(t)
                        LedgerMiniCell(
                            label = "Cobrado",
                            value = formatShortMoney(route.resolvedCollectedTotal),
                            valueColor = t.inkMint,
                            t = t,
                            modifier = Modifier.weight(1f)
                        )
                        LedgerMiniDivider(t)
                        LedgerMiniCell(
                            label = if (route.resolvedTotalPackages > 0) "Bolsas" else "Gastos",
                            value = if (route.resolvedTotalPackages > 0) {
                                "${route.resolvedTotalPackages}"
                            } else {
                                formatShortMoney(route.resolvedExpensesTotal)
                            },
                            valueColor = t.inkPlum,
                            t = t,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        LedgerMiniCell(
                            label = "Cobrado",
                            value = formatShortMoney(route.resolvedCollectedTotal),
                            valueColor = t.inkMint,
                            t = t,
                            modifier = Modifier.weight(1f)
                        )
                        LedgerMiniDivider(t)
                        LedgerMiniCell(
                            label = "Gastos",
                            value = formatShortMoney(route.resolvedExpensesTotal),
                            valueColor = t.inkPlum,
                            t = t,
                            modifier = Modifier.weight(1f)
                        )
                        LedgerMiniDivider(t)
                        val settColor = when {
                            route.resolvedSettlementStatus.equals("Cuadrado", true) -> t.inkMint
                            route.resolvedSettlementStatus.equals("Faltante", true) -> t.inkRose
                            route.resolvedSettlementStatus.equals("Sobrante", true) -> t.inkBlue
                            else -> t.inkAmber
                        }
                        LedgerMiniCell(
                            label = "Corte",
                            value = route.resolvedSettlementStatus,
                            valueColor = settColor,
                            t = t,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // ── Tira horizontal de etiquetas + botón expandir próximas paradas ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tags.forEach { tag ->
                        RouteMiniTag(tag = tag, isDark = isDark, t = t)
                    }
                }

                if (route.deliveries.isNotEmpty()) {
                    Spacer(Modifier.width(6.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(t.wellBg)
                            .clickable(onClick = onToggleExpand)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = if (isExpanded) "Ocultar" else "Paradas",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            color = t.inkSecondary
                        )
                        Icon(
                            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = t.inkSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // ── Vista previa inline desplegable de próximas paradas ──
            AnimatedVisibility(
                visible = isExpanded && nextStops.isNotEmpty(),
                enter = fadeIn(tween(160)) + expandVertically(tween(200)),
                exit = fadeOut(tween(120)) + shrinkVertically(tween(160))
            ) {
                RegiCarvedWell(
                    isDark = isDark,
                    cornerRadius = 15.dp,
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isClosed) "RESUMEN DE PARADAS" else "PRÓXIMAS PARADAS",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp,
                            letterSpacing = 0.5.sp,
                            color = t.inkMuted
                        )
                        nextStops.forEach { stop ->
                            InlineStopPreviewRow(stop = stop, t = t)
                        }
                        if (route.deliveries.size > nextStops.size) {
                            Text(
                                text = "+ ${route.deliveries.size - nextStops.size} parada(s) más dentro del detalle",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.5.sp,
                                color = t.inkPlum
                            )
                        }
                    }
                }
            }

            // ── Fila de botones de acción ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isClosed) {
                    RegiCompactBubbleButton(
                        text = "Abrir detalle",
                        icon = Icons.Rounded.Route,
                        tone = RegiPastelTone.MINT,
                        isDark = isDark,
                        height = 44.dp,
                        cornerRadius = 16.dp,
                        onClick = onManage,
                        modifier = Modifier.weight(1f)
                    )
                    RegiCompactBubbleButton(
                        text = if (isActive) "Reparto" else "Iniciar",
                        icon = Icons.Rounded.PlayArrow,
                        tone = if (isActive) RegiPastelTone.MAUVE else RegiPastelTone.BLUE,
                        isDark = isDark,
                        height = 44.dp,
                        cornerRadius = 16.dp,
                        onClick = onOpenDriver,
                        modifier = Modifier.weight(0.82f)
                    )
                } else {
                    RegiCompactBubbleButton(
                        text = if (route.isSettled) "Ver corte" else "Hacer corte",
                        icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                        tone = if (route.isSettled) RegiPastelTone.MINT else RegiPastelTone.LEMON,
                        isDark = isDark,
                        height = 44.dp,
                        cornerRadius = 16.dp,
                        onClick = onOpenSummary,
                        modifier = Modifier.weight(1f)
                    )
                    RegiCompactBubbleButton(
                        text = "Detalle",
                        icon = Icons.Rounded.Route,
                        tone = RegiPastelTone.NEUTRAL,
                        isDark = isDark,
                        height = 44.dp,
                        cornerRadius = 16.dp,
                        onClick = onManage,
                        modifier = Modifier.weight(0.76f)
                    )
                }
            }
        }
    }
}

@Composable
private fun RouteStatusPill(
    status: String,
    isDark: Boolean,
    t: RegiTactilePalette
) {
    val isActive = status.equals("Active", ignoreCase = true)
    val (bg, fg) = when {
        isActive -> (if (isDark) Mauve.copy(alpha = 0.24f) else Mauve.copy(alpha = 0.52f)) to t.inkPlum
        status.equals("Completed", true) ->
            (if (isDark) FrostedMint.copy(alpha = 0.22f) else FrostedMint.copy(alpha = 0.85f)) to t.inkMint
        status.equals("Canceled", true) ->
            (if (isDark) BabyPink.copy(alpha = 0.22f) else BabyPink.copy(alpha = 0.36f)) to t.inkRose
        else ->
            (if (isDark) LemonChiffon.copy(alpha = 0.20f) else LemonChiffon.copy(alpha = 0.92f)) to t.inkAmber
    }

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 2.5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (isActive) {
            RegiLivePulseDot(size = 5.5.dp)
        }
        Text(
            text = routeStatusLabel(status),
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = fg
        )
    }
}

@Composable
private fun LedgerMiniCell(
    label: String,
    value: String,
    valueColor: Color,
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
            color = t.inkSecondary,
            maxLines = 1
        )
        Text(
            text = value,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun LedgerMiniDivider(t: RegiTactilePalette) {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(26.dp)
            .background(t.divider)
    )
}

@Composable
private fun RouteMiniTag(
    tag: RouteTagType,
    isDark: Boolean,
    t: RegiTactilePalette
) {
    val (label, bg, fg) = when (tag) {
        RouteTagType.TRANSFER -> Triple(
            "Transferencia",
            if (isDark) IcyBlue.copy(alpha = 0.20f) else IcyBlue.copy(alpha = 0.44f),
            t.inkBlue
        )
        RouteTagType.TANDA -> Triple(
            "Tanda",
            if (isDark) Mauve.copy(alpha = 0.22f) else Mauve.copy(alpha = 0.48f),
            t.inkPlum
        )
        RouteTagType.MISSING_LOCATION -> Triple(
            "Sin GPS",
            if (isDark) LemonChiffon.copy(alpha = 0.20f) else LemonChiffon.copy(alpha = 0.90f),
            t.inkAmber
        )
        RouteTagType.FAILED -> Triple(
            "Incidencia",
            if (isDark) BabyPink.copy(alpha = 0.24f) else BabyPink.copy(alpha = 0.36f),
            t.inkRose
        )
        RouteTagType.UNPAID_DELIVERED -> Triple(
            "Sin pago",
            if (isDark) BabyPink.copy(alpha = 0.24f) else BabyPink.copy(alpha = 0.36f),
            t.inkRose
        )
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 7.5.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
private fun InlineStopPreviewRow(
    stop: RouteDeliveryDto,
    t: RegiTactilePalette
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(
                    when {
                        stop.status.equals("Delivered", true) -> FrostedMint.copy(alpha = if (t.isDark) 0.25f else 0.85f)
                        stop.status.equals("NotDelivered", true) -> BabyPink.copy(alpha = if (t.isDark) 0.25f else 0.45f)
                        else -> Mauve.copy(alpha = if (t.isDark) 0.25f else 0.55f)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "#${stop.sortOrder}",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp,
                color = t.ink
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stop.clientName,
                fontFamily = Poppins,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = t.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!stop.displayAddress.isNullOrBlank()) {
                Text(
                    text = stop.displayAddress.orEmpty(),
                    fontFamily = Poppins,
                    fontSize = 10.5.sp,
                    color = t.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Text(
            text = when {
                stop.isTandaDelivery -> "Tanda"
                stop.balanceDue > 0.01 -> formatShortMoney(stop.balanceDue)
                else -> "Pagado"
            },
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = when {
                stop.isTandaDelivery -> t.inkPlum
                stop.balanceDue > 0.01 -> t.inkAmber
                else -> t.inkMint
            }
        )
    }
}

@Composable
private fun OfflineNoticeBanner(
    text: String,
    isDark: Boolean,
    t: RegiTactilePalette
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isDark) LemonChiffon.copy(alpha = 0.16f) else LemonChiffon.copy(alpha = 0.85f))
            .border(1.dp, t.inkAmber.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = t.inkAmber, modifier = Modifier.size(18.dp))
        Text(
            text = text,
            fontFamily = Poppins,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = t.inkAmber
        )
    }
}

@Composable
private fun RoutesLoadingSkeleton(isDark: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(2) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(88.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(if (isDark) Color(0xFF352D40) else Color(0xFFEFE8F6))
                )
            }
        }
        repeat(3) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(if (isDark) Color(0xFF332B3E) else Color(0xFFF3EDF9))
            )
        }
    }
}

@Composable
private fun RoutesErrorCard(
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
                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = t.inkRose, modifier = Modifier.size(40.dp))
                Text(
                    text = "No pude cargar tus rutas",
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

@Composable
private fun RoutesEmptyStateCard(
    hasAnyRoutes: Boolean,
    hasFilters: Boolean,
    selectedTab: RoutesListTab,
    isDark: Boolean,
    t: RegiTactilePalette,
    onClearFilters: () -> Unit,
    onCreateRoute: () -> Unit
) {
    RegiTactileCard(isDark = isDark, contentPadding = PaddingValues(22.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (isDark) Mauve.copy(alpha = 0.22f) else Mauve.copy(alpha = 0.44f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (selectedTab == RoutesListTab.COMPLETED) Icons.Rounded.CheckCircle else Icons.Rounded.LocalShipping,
                    contentDescription = null,
                    tint = t.inkPlum,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = when {
                    hasFilters -> "Sin coincidencias con este filtro"
                    selectedTab == RoutesListTab.COMPLETED -> "Aún no hay rutas completadas"
                    else -> "Todo despejado por ahora"
                },
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp,
                color = t.ink
            )
            Text(
                text = when {
                    hasFilters -> "Prueba limpiar la búsqueda o cambiar el chip de filtro."
                    selectedTab == RoutesListTab.COMPLETED -> "Aquí aparecerán tus rutas cerradas y su estado de corte de caja."
                    else -> "Crea una nueva ruta optimizada para comenzar los repartos del día."
                },
                fontFamily = Poppins,
                fontSize = 12.5.sp,
                color = t.inkSecondary
            )
            if (hasFilters && hasAnyRoutes) {
                RegiCompactBubbleButton(
                    text = "Limpiar filtros",
                    tone = RegiPastelTone.BLUE,
                    isDark = isDark,
                    height = 44.dp,
                    onClick = onClearFilters
                )
            } else if (selectedTab == RoutesListTab.PENDING) {
                RegiCompactBubbleButton(
                    text = "Crear primera ruta",
                    icon = Icons.Rounded.Add,
                    tone = RegiPastelTone.MINT,
                    isDark = isDark,
                    height = 46.dp,
                    onClick = onCreateRoute
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RouteQuickActionsSheet(
    route: RouteListDto,
    isDark: Boolean,
    t: RegiTactilePalette,
    onDismiss: () -> Unit,
    onRename: () -> Unit,
    onShare: () -> Unit,
    onEditStops: () -> Unit,
    onOptimize: () -> Unit,
    onOpenSummary: () -> Unit,
    onDelete: () -> Unit
) {
    val isClosed = isRouteClosed(route)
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
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = route.displayName,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = t.ink
            )
            Text(
                text = "Ruta #${route.id} · ${route.deliveredCount}/${route.totalCount} entregas · ${routeStatusLabel(route.status)}",
                fontFamily = Poppins,
                fontSize = 12.sp,
                color = t.inkSecondary
            )
            Spacer(Modifier.height(4.dp))

            SheetActionItem(
                icon = Icons.Rounded.DriveFileRenameOutline,
                title = "Renombrar ruta",
                subtitle = "Pon un nombre claro (ej. Norte Mañana)",
                tone = RegiPastelTone.MAUVE,
                isDark = isDark,
                t = t,
                onClick = onRename
            )
            SheetActionItem(
                icon = Icons.Rounded.Share,
                title = "Compartir enlace de repartidor",
                subtitle = "Enviar por WhatsApp o copiar link",
                tone = RegiPastelTone.BLUE,
                isDark = isDark,
                t = t,
                onClick = onShare
            )
            if (!isClosed) {
                SheetActionItem(
                    icon = Icons.Rounded.EditRoad,
                    title = "Editar paradas de la ruta",
                    subtitle = "Agregar o quitar pedidos y tandas",
                    tone = RegiPastelTone.MINT,
                    isDark = isDark,
                    t = t,
                    onClick = onEditStops
                )
                SheetActionItem(
                    icon = Icons.Rounded.AutoFixHigh,
                    title = "Optimizar orden por GPS",
                    subtitle = "Recalcular el recorrido más corto",
                    tone = RegiPastelTone.LEMON,
                    isDark = isDark,
                    t = t,
                    onClick = onOptimize
                )
            }
            SheetActionItem(
                icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                title = "Corte y resumen financiero",
                subtitle = "Efectivo, transferencias, gastos y conciliación",
                tone = RegiPastelTone.MINT,
                isDark = isDark,
                t = t,
                onClick = onOpenSummary
            )
            SheetActionItem(
                icon = Icons.Rounded.DeleteOutline,
                title = "Eliminar ruta",
                subtitle = "Libera los pedidos pendientes al tablero",
                tone = RegiPastelTone.PINK,
                isDark = isDark,
                t = t,
                onClick = onDelete
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CamiActivitySheet(
    alerts: List<CamiAlertDto>,
    commonProducts: List<CommonProductDto>,
    isOffline: Boolean,
    isDark: Boolean,
    t: RegiTactilePalette,
    onDismiss: () -> Unit
) {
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Pulso C.A.M.I.",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = t.ink
            )
            if (isOffline) {
                OfflineNoticeBanner(
                    text = "Sin conexión a internet — mostrando datos guardados",
                    isDark = isDark,
                    t = t
                )
            }

            if (alerts.isEmpty()) {
                RegiCarvedWell(isDark = isDark) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = t.inkMint)
                        Text(
                            text = "Sin alertas pendientes. ¡Operación en calma!",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = t.ink
                        )
                    }
                }
            } else {
                alerts.take(5).forEach { alert ->
                    RegiCarvedWell(isDark = isDark) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = t.inkAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = alert.message,
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.5.sp,
                                color = t.ink
                            )
                        }
                    }
                }
            }

            if (commonProducts.isNotEmpty()) {
                HorizontalDivider(color = t.divider)
                Text(
                    text = "MÁS MOVIDOS EN REGI BAZAR",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    letterSpacing = 0.5.sp,
                    color = t.inkMuted
                )
                commonProducts.take(4).forEach { prod ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = prod.name,
                            fontFamily = Poppins,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = t.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${prod.count}× · ${formatShortMoney(prod.price)}",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = t.inkPlum
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RoutesOptionsSheet(
    isDark: Boolean,
    t: RegiTactilePalette,
    onDismiss: () -> Unit,
    onToggleTheme: () -> Unit,
    onRefresh: () -> Unit,
    onOpenInventory: () -> Unit,
    onLogout: () -> Unit
) {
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
                text = "Opciones",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = t.ink
            )
            SheetActionItem(
                icon = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                title = if (isDark) "Cambiar a modo claro" else "Cambiar a modo oscuro",
                subtitle = if (isDark) "Pasteles luminosos para día" else "Ciruela suave para reparto nocturno",
                tone = RegiPastelTone.LEMON,
                isDark = isDark,
                t = t,
                onClick = onToggleTheme
            )
            SheetActionItem(
                icon = Icons.Rounded.Inventory2,
                title = "Mi bodega · Inventario NFC",
                subtitle = "Cajas, artículos, conteos y etiquetas",
                tone = RegiPastelTone.MAUVE,
                isDark = isDark,
                t = t,
                onClick = onOpenInventory
            )
            SheetActionItem(
                icon = Icons.Rounded.Refresh,
                title = "Actualizar rutas ahora",
                subtitle = "Sincroniza el estado más reciente del servidor",
                tone = RegiPastelTone.BLUE,
                isDark = isDark,
                t = t,
                onClick = onRefresh
            )
            SheetActionItem(
                icon = Icons.AutoMirrored.Rounded.Logout,
                title = "Cerrar sesión",
                subtitle = "Salir de tu cuenta de administrador",
                tone = RegiPastelTone.PINK,
                isDark = isDark,
                t = t,
                onClick = onLogout
            )
        }
    }
}

@Composable
internal fun SheetActionItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tone: RegiPastelTone,
    isDark: Boolean,
    t: RegiTactilePalette,
    onClick: () -> Unit
) {
    val (bg, tint) = when (tone) {
        RegiPastelTone.MINT -> (if (isDark) FrostedMint.copy(alpha = 0.20f) else FrostedMint.copy(alpha = 0.75f)) to t.inkMint
        RegiPastelTone.BLUE -> (if (isDark) IcyBlue.copy(alpha = 0.20f) else IcyBlue.copy(alpha = 0.55f)) to t.inkBlue
        RegiPastelTone.MAUVE -> (if (isDark) Mauve.copy(alpha = 0.22f) else Mauve.copy(alpha = 0.52f)) to t.inkPlum
        RegiPastelTone.LEMON -> (if (isDark) LemonChiffon.copy(alpha = 0.18f) else LemonChiffon.copy(alpha = 0.85f)) to t.inkAmber
        RegiPastelTone.PINK -> (if (isDark) BabyPink.copy(alpha = 0.22f) else BabyPink.copy(alpha = 0.40f)) to t.inkRose
        RegiPastelTone.NEUTRAL -> t.wellBg to t.ink
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(t.wellBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(bg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                color = t.ink
            )
            Text(
                text = subtitle,
                fontFamily = Poppins,
                fontSize = 11.5.sp,
                color = t.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RenameRouteDialog(
    route: RouteListDto,
    t: RegiTactilePalette,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember(route.id) { mutableStateOf(route.name ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Renombrar ruta #${route.id}",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                color = t.ink
            )
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 100) name = it },
                singleLine = true,
                label = { Text("Nombre de la ruta", fontFamily = Poppins) },
                placeholder = { Text("Ej. Ruta Norte · Mañana", fontFamily = Poppins) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name) },
                enabled = name.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4BB583),
                    contentColor = Color.White
                )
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

private fun shareRouteLink(context: Context, route: RouteListDto) {
    val link = route.driverLink
        ?: "https://regibazarapi.onrender.com/api/driver/${route.driverToken}"
    val shareText = "${route.displayName} (${route.totalCount} paradas)\n$link"
    context.startActivity(
        Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            },
            "Compartir ruta"
        )
    )
}

internal fun formatShortMoney(value: Double): String {
    val nf = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-MX"))
    if (value % 1.0 == 0.0) {
        nf.maximumFractionDigits = 0
    }
    return nf.format(value)
}

internal fun formatRouteDateShort(raw: String): String {
    val parsed: LocalDateTime? = runCatching {
        OffsetDateTime.parse(raw).toLocalDateTime()
    }.getOrElse {
        runCatching { LocalDateTime.parse(raw.take(19)) }.getOrNull()
    }
    if (parsed == null) return raw.take(10)
    val today = LocalDate.now()
    val timeText = parsed.format(DateTimeFormatter.ofPattern("HH:mm"))
    return when (parsed.toLocalDate()) {
        today -> "Hoy · $timeText"
        today.minusDays(1) -> "Ayer · $timeText"
        else -> parsed.format(DateTimeFormatter.ofPattern("d MMM · HH:mm", Locale.forLanguageTag("es-MX")))
    }
}
