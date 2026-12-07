package com.example.regibazarapp.ui.screens.routes

import com.example.regibazarapp.data.models.RouteDeliveryDto
import com.example.regibazarapp.data.models.RouteListDto
import com.example.regibazarapp.data.models.RoutesOverviewDto
import com.example.regibazarapp.ui.utils.filterRoutes

enum class RoutesListTab {
    PENDING,
    COMPLETED
}

enum class RoutesQuickFilter {
    ALL,
    ACTIVE,
    PENDING_START,
    WITH_ALERTS,
    TANDAS,
    UNSETTLED,
    SETTLED
}

enum class RouteTagType {
    TRANSFER,
    TANDA,
    MISSING_LOCATION,
    FAILED,
    UNPAID_DELIVERED
}

data class RoutesOperationalPulse(
    val pendingRoutesCount: Int,
    val activeRoutesCount: Int,
    val completedRoutesCount: Int,
    val stopsRemaining: Int,
    val stopsDelivered: Int,
    val expectedToCollect: Double,
    val collectedInPending: Double,
    val collectedInCompleted: Double,
    val unsettledCompletedCount: Int,
    val readyOrdersCount: Int?,
    val readyOrdersWithoutCoords: Int,
    val readyTandasCount: Int
)

fun isRouteClosed(route: RouteListDto): Boolean =
    route.status.equals("Completed", ignoreCase = true) ||
        route.status.equals("Canceled", ignoreCase = true)

fun routesForTab(
    routes: List<RouteListDto>,
    query: String,
    tab: RoutesListTab
): List<RouteListDto> {
    val searchedRoutes = filterRoutes(routes, query, status = null)
    return searchedRoutes.filter { route ->
        val isClosed = isRouteClosed(route)
        when (tab) {
            RoutesListTab.PENDING -> !isClosed
            RoutesListTab.COMPLETED -> isClosed
        }
    }
}

fun routesForTabAndFilter(
    routes: List<RouteListDto>,
    query: String,
    tab: RoutesListTab,
    quickFilter: RoutesQuickFilter
): List<RouteListDto> {
    val tabRoutes = routesForTab(routes, query, tab)
    return when (quickFilter) {
        RoutesQuickFilter.ALL -> tabRoutes
        RoutesQuickFilter.ACTIVE -> tabRoutes.filter { it.status.equals("Active", ignoreCase = true) }
        RoutesQuickFilter.PENDING_START -> tabRoutes.filter { it.status.equals("Pending", ignoreCase = true) }
        RoutesQuickFilter.WITH_ALERTS -> tabRoutes.filter { routeHasAlerts(it) }
        RoutesQuickFilter.TANDAS -> tabRoutes.filter { r -> r.deliveries.any { it.isTandaDelivery } }
        RoutesQuickFilter.UNSETTLED -> tabRoutes.filter { !it.isSettled && !it.status.equals("Canceled", ignoreCase = true) }
        RoutesQuickFilter.SETTLED -> tabRoutes.filter { it.isSettled }
    }
}

fun routeHasAlerts(route: RouteListDto): Boolean =
    route.failedCount > 0 ||
        route.resolvedUnpaidDeliveredCount > 0 ||
        route.deliveries.any { it.latitude == null || it.longitude == null }

fun computeRoutesOperationalPulse(
    routes: List<RouteListDto>,
    overview: RoutesOverviewDto?
): RoutesOperationalPulse {
    val pending = routes.filterNot(::isRouteClosed)
    val completed = routes.filter(::isRouteClosed)
    val unsettledLocal = completed.count {
        !it.isSettled && !it.status.equals("Canceled", ignoreCase = true)
    }

    return RoutesOperationalPulse(
        pendingRoutesCount = pending.size,
        activeRoutesCount = pending.count { it.status.equals("Active", ignoreCase = true) },
        completedRoutesCount = completed.size,
        stopsRemaining = pending.sumOf { it.pendingCount },
        stopsDelivered = pending.sumOf { it.deliveredCount },
        expectedToCollect = pending.sumOf(::expectedRouteCollection),
        collectedInPending = pending.sumOf { it.resolvedCollectedTotal },
        collectedInCompleted = completed.sumOf { it.resolvedCollectedTotal },
        unsettledCompletedCount = overview?.unsettledCompletedRoutesCount ?: unsettledLocal,
        readyOrdersCount = overview?.readyOrdersCount,
        readyOrdersWithoutCoords = overview?.readyOrdersWithoutCoords ?: 0,
        readyTandasCount = overview?.readyTandasCount ?: 0
    )
}

fun routeTagTypes(route: RouteListDto): List<RouteTagType> = buildList {
    if (route.deliveries.any { delivery ->
            delivery.paymentMethod?.contains("transfer", ignoreCase = true) == true ||
                delivery.payments.orEmpty().any { it.method.contains("transfer", ignoreCase = true) }
        }
    ) {
        add(RouteTagType.TRANSFER)
    }

    if (route.deliveries.any { it.isTandaDelivery }) {
        add(RouteTagType.TANDA)
    }

    if (route.deliveries.any { it.latitude == null || it.longitude == null }) {
        add(RouteTagType.MISSING_LOCATION)
    }

    if (route.failedCount > 0) {
        add(RouteTagType.FAILED)
    }

    if (route.resolvedUnpaidDeliveredCount > 0) {
        add(RouteTagType.UNPAID_DELIVERED)
    }
}

fun nextPendingDeliveries(route: RouteListDto, limit: Int = 3): List<RouteDeliveryDto> {
    val sorted = route.deliveries.sortedBy { it.sortOrder }
    val pending = sorted.filter {
        !it.status.equals("Delivered", ignoreCase = true) &&
            !it.status.equals("NotDelivered", ignoreCase = true)
    }
    return (if (pending.isNotEmpty()) pending else sorted).take(limit)
}

fun expectedRouteCollection(route: RouteListDto): Double =
    route.deliveries.sumOf { delivery -> delivery.balanceDue.coerceAtLeast(0.0) }

fun routeStatusLabel(status: String): String = when {
    status.equals("Active", ignoreCase = true) -> "En curso"
    status.equals("Completed", ignoreCase = true) -> "Completada"
    status.equals("Canceled", ignoreCase = true) -> "Cancelada"
    else -> "Pendiente"
}
