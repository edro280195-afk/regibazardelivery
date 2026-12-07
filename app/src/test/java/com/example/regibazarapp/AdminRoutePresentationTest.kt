package com.example.regibazarapp

import com.example.regibazarapp.data.models.RouteDeliveryDto
import com.example.regibazarapp.data.models.RouteListDto
import com.example.regibazarapp.ui.screens.adminroute.AdminStopFilter
import com.example.regibazarapp.ui.screens.adminroute.StopPaymentTone
import com.example.regibazarapp.ui.screens.adminroute.adminExpectedCollection
import com.example.regibazarapp.ui.screens.adminroute.buildReorderRangeBuckets
import com.example.regibazarapp.ui.screens.adminroute.filterAdminStops
import com.example.regibazarapp.ui.screens.adminroute.nextActiveStopPosition
import com.example.regibazarapp.ui.screens.adminroute.stopPaymentInfo
import org.junit.Assert.assertEquals
import org.junit.Test

class AdminRoutePresentationTest {
    @Test
    fun expectedCollection_ignoresNegativeBalances() {
        val route = route(
            deliveries = listOf(
                delivery(id = 1, balanceDue = 420.0),
                delivery(id = 2, balanceDue = -10.0)
            )
        )

        assertEquals(420.0, adminExpectedCollection(route), 0.0)
    }

    @Test
    fun stopPaymentInfo_prioritizesTandaAndPendingCollection() {
        val tanda = stopPaymentInfo(
            delivery(id = 1, kind = "Tanda", tandaName = "LED Premium", balanceDue = 500.0)
        )
        val collection = stopPaymentInfo(delivery(id = 2, balanceDue = 325.0))

        assertEquals(StopPaymentTone.TANDA, tanda.tone)
        assertEquals("LED Premium · no cobrar", tanda.label)
        assertEquals(StopPaymentTone.MONEY, collection.tone)
    }

    @Test
    fun reorderRangeBuckets_splits40StopsIntoFourRangesAndSkipsSmallRoutes() {
        assertEquals(emptyList<String>(), buildReorderRangeBuckets(8).map { it.label })
        assertEquals(
            listOf("1–10", "11–20", "21–30", "31–40"),
            buildReorderRangeBuckets(40).map { it.label }
        )
        assertEquals(
            listOf("1–10", "11–20", "21–27"),
            buildReorderRangeBuckets(27).map { it.label }
        )
    }

    @Test
    fun filterAdminStops_andNextActivePosition_handleDeliveredAndPending() {
        val stops = listOf(
            delivery(id = 1, balanceDue = 0.0).copy(status = "Delivered"),
            delivery(id = 2, balanceDue = 450.0).copy(status = "Pending"),
            delivery(id = 3, balanceDue = 200.0).copy(status = "NotDelivered")
        )

        assertEquals(2, nextActiveStopPosition(stops))
        assertEquals(listOf(2), filterAdminStops(stops, AdminStopFilter.PENDING).map { it.deliveryId })
        assertEquals(listOf(2, 3), filterAdminStops(stops, AdminStopFilter.WITH_BALANCE).map { it.deliveryId })
        assertEquals(listOf(1), filterAdminStops(stops, AdminStopFilter.DELIVERED).map { it.deliveryId })
        assertEquals(listOf(3), filterAdminStops(stops, AdminStopFilter.INCIDENTS).map { it.deliveryId })
    }

    private fun route(deliveries: List<RouteDeliveryDto>) = RouteListDto(
        id = 85,
        driverToken = "token",
        driverLink = null,
        status = "Pending",
        createdAt = "2026-06-27T09:30:00",
        startedAt = null,
        deliveries = deliveries
    )

    private fun delivery(
        id: Int,
        kind: String = "Order",
        tandaName: String? = null,
        balanceDue: Double = 0.0
    ) = RouteDeliveryDto(
        deliveryId = id,
        orderId = id,
        sortOrder = id,
        clientName = "Clienta $id",
        clientAddress = "Dirección $id",
        latitude = 27.4,
        longitude = -99.5,
        status = "Pending",
        total = 100.0,
        deliveredAt = null,
        notes = null,
        failureReason = null,
        evidenceUrls = emptyList(),
        clientPhone = null,
        paymentMethod = null,
        payments = emptyList(),
        items = emptyList(),
        amountPaid = 0.0,
        balanceDue = balanceDue,
        deliveryInstructions = null,
        arrivedAt = null,
        kind = kind,
        tandaName = tandaName
    )
}
