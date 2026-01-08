package com.evcharger.kiosk.domain.model

import java.time.Duration
import java.time.Instant

data class ChargingSession(
    val id: String,
    val chargerId: String,
    val connectorId: String,
    val userId: String?,
    val startTime: Instant,
    val endTime: Instant?,
    val status: ChargingSessionStatus,
    val meterStart: Double,
    val meterEnd: Double?,
    val energyDelivered: Double,
    val cost: Money?,
    val paymentStatus: PaymentStatus?
) {
    val duration: Duration?
        get() = endTime?.let { Duration.between(startTime, it) }

    val isActive: Boolean
        get() = status == ChargingSessionStatus.STARTING || status == ChargingSessionStatus.IN_PROGRESS

    val isCompleted: Boolean
        get() = status == ChargingSessionStatus.COMPLETED
}

enum class ChargingSessionStatus {
    STARTING,
    IN_PROGRESS,
    STOPPING,
    COMPLETED,
    FAILED,
    CANCELLED
}

enum class PaymentStatus {
    PENDING,
    AUTHORIZED,
    CAPTURED,
    REFUNDED,
    FAILED
}
