package com.evcharger.kiosk.domain.model

import java.time.Instant
import java.time.LocalTime

data class Charger(
    val id: String,
    val name: String,
    val location: Location,
    val status: ChargerStatus,
    val connectors: List<Connector>,
    val operatingHours: OperatingHours,
    val lastUpdated: Instant
)

data class Location(
    val address: String,
    val latitude: Double,
    val longitude: Double
)

enum class ChargerStatus {
    AVAILABLE,
    IN_USE,
    MAINTENANCE,
    OFFLINE,
    FAULT
}

data class OperatingHours(
    val is24Hours: Boolean,
    val openTime: LocalTime?,
    val closeTime: LocalTime?
) {
    fun isOpen(currentTime: LocalTime): Boolean {
        if (is24Hours) return true
        val open = openTime ?: return false
        val close = closeTime ?: return false
        return currentTime in open..close
    }
}
