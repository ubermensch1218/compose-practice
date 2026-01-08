package com.evcharger.kiosk.domain.model

import java.time.Duration
import java.time.Instant

data class RealTimeChargingData(
    val sessionId: String,
    val timestamp: Instant,
    val energyDelivered: Double,
    val currentPower: Double,
    val voltage: Double,
    val current: Double,
    val batteryLevel: Int?,
    val estimatedRemainingTime: Duration?,
    val estimatedCost: Money
) {
    val displayEnergy: String get() = String.format("%.1f kWh", energyDelivered)
    val displayPower: String get() = String.format("%.1f kW", currentPower)
    val displayBattery: String? get() = batteryLevel?.let { "$it%" }
}
