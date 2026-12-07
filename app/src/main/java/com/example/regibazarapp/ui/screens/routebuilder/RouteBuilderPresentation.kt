package com.example.regibazarapp.ui.screens.routebuilder

import com.example.regibazarapp.data.models.AvailableTandaDto
import com.example.regibazarapp.data.models.OrderSummaryDto
import com.example.regibazarapp.data.models.PreviewRouteResponse
import com.example.regibazarapp.data.models.PreviewStopDto
import com.example.regibazarapp.ui.utils.formatRouteMoney
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/** Periodos disponibles para revisar pedidos por fecha de creación. */
enum class OrderAgeFilter(val label: String) {
    ALL("Todos"),
    UP_TO_15_DAYS("0–15 días"),
    FROM_16_TO_30_DAYS("16–30 días"),
    MORE_THAN_30_DAYS("+30 días")
}

/** Filtros rápidos en una sola fila para el Armador de Rutas v2. */
enum class RouteBuilderQuickFilter(val label: String) {
    ALL("Todos"),
    SELECTED("Elegidos"),
    FAILED_RETRY("Reintentos"),
    MISSING_BAGS("Sin bolsas"),
    MISSING_GPS("Sin GPS"),
    UP_TO_15_DAYS("0–15d"),
    FROM_16_TO_30_DAYS("16–30d"),
    MORE_THAN_30_DAYS("+30d")
}

fun filterBuilderOrders(
    orders: List<OrderSummaryDto>,
    selectedOrderIds: Set<Int>,
    filter: RouteBuilderQuickFilter,
    todayUtc: LocalDate = LocalDate.now(ZoneOffset.UTC)
): List<OrderSummaryDto> {
    val filtered = when (filter) {
        RouteBuilderQuickFilter.ALL -> orders
        RouteBuilderQuickFilter.SELECTED -> orders.filter { it.id in selectedOrderIds }
        RouteBuilderQuickFilter.FAILED_RETRY -> orders.filter { it.isFailedRetry }
        RouteBuilderQuickFilter.MISSING_BAGS -> orders.filter { !it.packagesConfirmed }
        RouteBuilderQuickFilter.MISSING_GPS -> orders.filter { !it.hasCoordinates }
        RouteBuilderQuickFilter.UP_TO_15_DAYS -> orders.filter { matchesOrderAgeFilter(it, OrderAgeFilter.UP_TO_15_DAYS, todayUtc) }
        RouteBuilderQuickFilter.FROM_16_TO_30_DAYS -> orders.filter { matchesOrderAgeFilter(it, OrderAgeFilter.FROM_16_TO_30_DAYS, todayUtc) }
        RouteBuilderQuickFilter.MORE_THAN_30_DAYS -> orders.filter { matchesOrderAgeFilter(it, OrderAgeFilter.MORE_THAN_30_DAYS, todayUtc) }
    }
    return filtered.sortedWith(
        compareByDescending<OrderSummaryDto> { it.isFailedRetry }
            .thenByDescending {
                orderCreatedDateUtc(it.createdAt)
                    ?.takeIf { createdDate -> !createdDate.isAfter(todayUtc) }
                    ?.toEpochDay()
                    ?: Long.MIN_VALUE
            }
            .thenByDescending { it.id }
    )
}

fun builderQuickFilterCounts(
    orders: List<OrderSummaryDto>,
    selectedOrderIds: Set<Int>,
    todayUtc: LocalDate = LocalDate.now(ZoneOffset.UTC)
): Map<RouteBuilderQuickFilter, Int> = mapOf(
    RouteBuilderQuickFilter.ALL to orders.size,
    RouteBuilderQuickFilter.SELECTED to orders.count { it.id in selectedOrderIds },
    RouteBuilderQuickFilter.FAILED_RETRY to orders.count { it.isFailedRetry },
    RouteBuilderQuickFilter.MISSING_BAGS to orders.count { !it.packagesConfirmed },
    RouteBuilderQuickFilter.MISSING_GPS to orders.count { !it.hasCoordinates },
    RouteBuilderQuickFilter.UP_TO_15_DAYS to orders.count { matchesOrderAgeFilter(it, OrderAgeFilter.UP_TO_15_DAYS, todayUtc) },
    RouteBuilderQuickFilter.FROM_16_TO_30_DAYS to orders.count { matchesOrderAgeFilter(it, OrderAgeFilter.FROM_16_TO_30_DAYS, todayUtc) },
    RouteBuilderQuickFilter.MORE_THAN_30_DAYS to orders.count { matchesOrderAgeFilter(it, OrderAgeFilter.MORE_THAN_30_DAYS, todayUtc) }
)

fun orderShortAgeTag(
    order: OrderSummaryDto,
    todayUtc: LocalDate = LocalDate.now(ZoneOffset.UTC)
): String {
    val createdDate = orderCreatedDateUtc(order.createdAt) ?: return "Fecha ?"
    val ageInDays = ChronoUnit.DAYS.between(createdDate, todayUtc)
    return when {
        ageInDays < 0 -> "Fecha ?"
        ageInDays == 0L -> "Hoy"
        ageInDays == 1L -> "Ayer"
        else -> "Hace ${ageInDays}d"
    }
}

fun previewOptimizerLabel(preview: PreviewRouteResponse): String = when (preview.optimizerSource) {
    "ors-vroom" -> "ORS · Calles reales"
    "google-routes-v2" -> "Google · Calles reales"
    "distance-matrix+2opt", "haversine+2opt" -> "Local · Línea recta"
    "haversine-fallback" -> "Respaldo local"
    "no-coords" -> "Sin coordenadas"
    else -> preview.optimizerSource.ifBlank { "Optimizado" }
}

/** Filtra pedidos por antigüedad y coloca primero los más recientes. */
fun filterOrdersByAge(
    orders: List<OrderSummaryDto>,
    filter: OrderAgeFilter,
    todayUtc: LocalDate = LocalDate.now(ZoneOffset.UTC)
): List<OrderSummaryDto> = orders
    .filter { order -> matchesOrderAgeFilter(order, filter, todayUtc) }
    .sortedWith(
        compareByDescending<OrderSummaryDto> {
            orderCreatedDateUtc(it.createdAt)
                ?.takeIf { createdDate -> !createdDate.isAfter(todayUtc) }
                ?.toEpochDay()
                ?: Long.MIN_VALUE
        }
            .thenByDescending { it.id }
    )

/** Cuenta pedidos por periodo; los pedidos sin fecha quedan dentro de «Todos». */
fun orderAgeFilterCounts(
    orders: List<OrderSummaryDto>,
    todayUtc: LocalDate = LocalDate.now(ZoneOffset.UTC)
): Map<OrderAgeFilter, Int> = OrderAgeFilter.entries.associateWith { filter ->
    orders.count { order -> matchesOrderAgeFilter(order, filter, todayUtc) }
}

/** Indica si la fecha de creación falta o apunta a un día futuro. */
fun orderNeedsDateReview(
    order: OrderSummaryDto,
    todayUtc: LocalDate = LocalDate.now(ZoneOffset.UTC)
): Boolean {
    val createdDate = orderCreatedDateUtc(order.createdAt) ?: return true
    return ChronoUnit.DAYS.between(createdDate, todayUtc) < 0
}

/** Devuelve una fecha legible y marca datos de creación que requieren revisión. */
fun orderCreationLabel(
    order: OrderSummaryDto,
    todayUtc: LocalDate = LocalDate.now(ZoneOffset.UTC)
): String {
    val createdDate = orderCreatedDateUtc(order.createdAt)
        ?: return "Fecha de creación no disponible · revisar"
    val ageInDays = ChronoUnit.DAYS.between(createdDate, todayUtc)
    val datePattern = if (createdDate.year == todayUtc.year) "d MMM" else "d MMM yyyy"
    val formattedDate = createdDate.format(
        DateTimeFormatter.ofPattern(datePattern, Locale.forLanguageTag("es-MX"))
    )

    return when {
        ageInDays < 0 -> "Fecha futura · revisar ($formattedDate)"
        ageInDays == 0L -> "Creado hoy · $formattedDate"
        ageInDays == 1L -> "Creado ayer · $formattedDate"
        else -> "Hace $ageInDays días · $formattedDate"
    }
}

private fun matchesOrderAgeFilter(
    order: OrderSummaryDto,
    filter: OrderAgeFilter,
    todayUtc: LocalDate
): Boolean {
    if (filter == OrderAgeFilter.ALL) return true

    val createdDate = orderCreatedDateUtc(order.createdAt) ?: return false
    val ageInDays = ChronoUnit.DAYS.between(createdDate, todayUtc)

    return when (filter) {
        OrderAgeFilter.ALL -> true
        OrderAgeFilter.UP_TO_15_DAYS -> ageInDays in 0L..15L
        OrderAgeFilter.FROM_16_TO_30_DAYS -> ageInDays in 16L..30L
        OrderAgeFilter.MORE_THAN_30_DAYS -> ageInDays > 30L
    }
}

private fun orderCreatedDateUtc(createdAt: String): LocalDate? {
    val value = createdAt.trim()
    if (value.isEmpty()) return null

    return runCatching { Instant.parse(value).atOffset(ZoneOffset.UTC).toLocalDate() }.getOrNull()
        ?: runCatching { OffsetDateTime.parse(value).withOffsetSameInstant(ZoneOffset.UTC).toLocalDate() }.getOrNull()
        ?: runCatching { LocalDateTime.parse(value).toLocalDate() }.getOrNull()
        ?: runCatching { LocalDate.parse(value) }.getOrNull()
}

enum class RouteBuilderPaymentTone {
    MONEY,
    TRANSFER,
    SETTLED,
    TANDA
}

data class RouteBuilderPaymentInfo(
    val label: String,
    val amount: Double,
    val tone: RouteBuilderPaymentTone
)

data class RouteBuilderSelectionSummary(
    val selectedOrders: Int,
    val selectedTandas: Int,
    val selectedStops: Int,
    val missingCoordinates: Int,
    val expectedCollection: Double,
    val missingBags: Int = 0,
    val failedRetriesSelected: Int = 0
)

fun orderCandidatePaymentInfo(order: OrderSummaryDto): RouteBuilderPaymentInfo {
    val pendingAmount = when {
        order.balanceDue > 0.01 -> order.balanceDue
        order.amountPaid <= 0.01 -> order.total.coerceAtLeast(0.0)
        else -> 0.0
    }

    return when {
        pendingAmount > 0.01 -> RouteBuilderPaymentInfo(
            label = "${formatRouteMoney(pendingAmount)} por cobrar",
            amount = pendingAmount,
            tone = RouteBuilderPaymentTone.MONEY
        )

        order.paymentMethod?.contains("transfer", ignoreCase = true) == true -> {
            RouteBuilderPaymentInfo(
                label = "Transferencia cubierta",
                amount = 0.0,
                tone = RouteBuilderPaymentTone.TRANSFER
            )
        }

        else -> RouteBuilderPaymentInfo(
            label = "Sin cobro pendiente",
            amount = 0.0,
            tone = RouteBuilderPaymentTone.SETTLED
        )
    }
}

fun tandaCandidatePaymentInfo(tanda: AvailableTandaDto): RouteBuilderPaymentInfo =
    RouteBuilderPaymentInfo(
        label = "${tanda.tandaName} · semana ${tanda.week}/${tanda.totalWeeks}",
        amount = 0.0,
        tone = RouteBuilderPaymentTone.TANDA
    )

fun routeBuilderSelectionSummary(state: RouteBuilderUiState): RouteBuilderSelectionSummary {
    val selectedOrders = state.orders.filter { order -> order.id in state.selectedOrderIds }
    val selectedTandas = state.tandas.filter { tanda -> tanda.tandaParticipantId in state.selectedTandaIds }

    return RouteBuilderSelectionSummary(
        selectedOrders = selectedOrders.size,
        selectedTandas = selectedTandas.size,
        selectedStops = selectedOrders.size + selectedTandas.size,
        missingCoordinates = selectedOrders.count { !it.hasCoordinates } + selectedTandas.count { !it.hasCoordinates },
        expectedCollection = selectedOrders.sumOf { orderCandidatePaymentInfo(it).amount },
        missingBags = selectedOrders.count { !it.packagesConfirmed },
        failedRetriesSelected = selectedOrders.count { it.isFailedRetry }
    )
}

fun orderProductSummary(order: OrderSummaryDto): String {
    val namedProducts = order.items
        .map { item -> item.productName.trim() }
        .filter { it.isNotBlank() }
        .distinct()
        .take(2)

    return when {
        namedProducts.isNotEmpty() && order.items.size > namedProducts.size ->
            namedProducts.joinToString(" · ") + " +${order.items.size - namedProducts.size}"

        namedProducts.isNotEmpty() -> namedProducts.joinToString(" · ")
        order.itemsCount > 0 -> "${order.itemsCount} productos"
        else -> "Pedido sin detalle de productos"
    }
}

fun tandaProductSummary(tanda: AvailableTandaDto): String =
    listOfNotNull(
        tanda.tandaProductName?.takeIf { it.isNotBlank() },
        tanda.variant?.takeIf { it.isNotBlank() }?.let { "Variante: $it" }
    ).joinToString(" · ").ifBlank { "Tanda sin producto capturado" }

fun previewExpectedCollection(preview: PreviewRouteResponse): Double =
    preview.stops
        .filterNot { stop -> stop.kind.equals("Tanda", ignoreCase = true) }
        .sumOf { stop -> stop.total.coerceAtLeast(0.0) }

fun previewStopPaymentLabel(stop: PreviewStopDto): String =
    if (stop.kind.equals("Tanda", ignoreCase = true)) {
        val name = stop.tandaName?.takeIf { it.isNotBlank() } ?: "Tanda"
        val week = stop.tandaWeek?.let { " · semana $it" }.orEmpty()
        "$name$week"
    } else {
        formatRouteMoney(stop.total)
    }
