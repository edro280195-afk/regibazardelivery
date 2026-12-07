package com.example.regibazarapp.ui.screens.adminroute

import com.example.regibazarapp.data.models.RouteDeliveryDto
import com.example.regibazarapp.data.models.RouteListDto
import com.example.regibazarapp.ui.utils.formatRouteMoney

enum class AdminRouteStatusTone {
    ACTIVE,
    COMPLETED,
    CANCELED,
    PENDING
}

enum class StopPaymentTone {
    MONEY,
    SUCCESS,
    TANDA
}

enum class AdminStopFilter {
    ALL,
    PENDING,
    WITH_BALANCE,
    DELIVERED,
    INCIDENTS
}

data class StopPaymentInfo(
    val label: String,
    val tone: StopPaymentTone
)

data class ReorderRangeBucket(
    val startPosition: Int,
    val endPosition: Int
) {
    val label: String get() = "$startPosition–$endPosition"
}

fun adminRouteStatusLabel(status: String): String = when {
    status.equals("Active", ignoreCase = true) -> "En curso"
    status.equals("Completed", ignoreCase = true) -> "Completada"
    status.equals("Canceled", ignoreCase = true) -> "Cancelada"
    else -> "Pendiente"
}

fun adminRouteStatusTone(status: String): AdminRouteStatusTone = when {
    status.equals("Active", ignoreCase = true) -> AdminRouteStatusTone.ACTIVE
    status.equals("Completed", ignoreCase = true) -> AdminRouteStatusTone.COMPLETED
    status.equals("Canceled", ignoreCase = true) -> AdminRouteStatusTone.CANCELED
    else -> AdminRouteStatusTone.PENDING
}

fun adminExpectedCollection(route: RouteListDto): Double =
    route.deliveries.sumOf { delivery -> delivery.balanceDue.coerceAtLeast(0.0) }

fun routeTotalItemsCount(route: RouteListDto): Int =
    route.deliveries.sumOf { d ->
        val items = d.items.orEmpty()
        if (items.isNotEmpty()) items.sumOf { it.quantity.coerceAtLeast(1) }
        else if (d.isTandaDelivery) 1
        else 0
    }

fun nextActiveStopPosition(deliveries: List<RouteDeliveryDto>): Int {
    val idx = deliveries.indexOfFirst {
        !it.status.equals("Delivered", ignoreCase = true) &&
            !it.status.equals("NotDelivered", ignoreCase = true)
    }
    return if (idx >= 0) idx + 1 else 1
}

fun filterAdminStops(
    deliveries: List<RouteDeliveryDto>,
    filter: AdminStopFilter
): List<RouteDeliveryDto> = when (filter) {
    AdminStopFilter.ALL -> deliveries
    AdminStopFilter.PENDING -> deliveries.filter {
        !it.status.equals("Delivered", ignoreCase = true) &&
            !it.status.equals("NotDelivered", ignoreCase = true)
    }
    AdminStopFilter.WITH_BALANCE -> deliveries.filter { !it.isTandaDelivery && it.balanceDue > 0.01 }
    AdminStopFilter.DELIVERED -> deliveries.filter { it.status.equals("Delivered", ignoreCase = true) }
    AdminStopFilter.INCIDENTS -> deliveries.filter {
        it.status.equals("NotDelivered", ignoreCase = true) ||
            (!it.isTandaDelivery && it.status.equals("Delivered", ignoreCase = true) && it.balanceDue > 0.01) ||
            it.latitude == null || it.longitude == null
    }
}

fun stopItemsTeaser(delivery: RouteDeliveryDto): String {
    if (delivery.isTandaDelivery) {
        val product = delivery.tandaProductName?.takeIf(String::isNotBlank)
            ?: delivery.tandaName?.takeIf(String::isNotBlank)
            ?: "Entrega de tanda"
        val week = if (delivery.tandaWeek != null && delivery.tandaTotalWeeks != null) {
            " · Sem ${delivery.tandaWeek}/${delivery.tandaTotalWeeks}"
        } else {
            ""
        }
        return "$product$week"
    }

    val items = delivery.items.orEmpty()
    if (items.isEmpty()) {
        val pkgs = delivery.packages.orEmpty().size
        return if (pkgs > 0) "$pkgs bolsa(s) QR" else "Toca para ver detalles y notas"
    }

    val totalQty = items.sumOf { it.quantity.coerceAtLeast(1) }
    val previewNames = items.take(2).joinToString(", ") { it.productName }
    val extra = if (items.size > 2) " +${items.size - 2}" else ""
    return "$totalQty art. · $previewNames$extra"
}

fun buildReorderRangeBuckets(totalStops: Int, bucketSize: Int = 10): List<ReorderRangeBucket> {
    if (totalStops <= bucketSize) return emptyList()
    val result = mutableListOf<ReorderRangeBucket>()
    var start = 1
    while (start <= totalStops) {
        val end = minOf(totalStops, start + bucketSize - 1)
        result.add(ReorderRangeBucket(start, end))
        start += bucketSize
    }
    return result
}

fun stopPaymentInfo(delivery: RouteDeliveryDto): StopPaymentInfo = when {
    delivery.isTandaDelivery -> StopPaymentInfo(
        label = "${delivery.tandaName?.takeIf(String::isNotBlank) ?: "Tanda"} · no cobrar",
        tone = StopPaymentTone.TANDA
    )

    delivery.balanceDue > 0.01 -> StopPaymentInfo(
        label = "${formatRouteMoney(delivery.balanceDue)} por cobrar",
        tone = StopPaymentTone.MONEY
    )

    delivery.paymentMethod?.contains("transfer", ignoreCase = true) == true -> StopPaymentInfo(
        label = "${formatRouteMoney(0.0)} · transferencia",
        tone = StopPaymentTone.SUCCESS
    )

    else -> StopPaymentInfo(
        label = "Sin cobro pendiente",
        tone = StopPaymentTone.SUCCESS
    )
}

fun stopDisplayAddress(delivery: RouteDeliveryDto): String =
    delivery.displayAddress ?: "Sin dirección registrada"
