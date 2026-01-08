package com.evcharger.kiosk.data.mapper

import com.evcharger.kiosk.data.dto.ChargerDto
import com.evcharger.kiosk.data.dto.ConnectorDto
import com.evcharger.kiosk.data.dto.LocationDto
import com.evcharger.kiosk.data.dto.OperatingHoursDto
import com.evcharger.kiosk.domain.model.Charger
import com.evcharger.kiosk.domain.model.ChargerStatus
import com.evcharger.kiosk.domain.model.Connector
import com.evcharger.kiosk.domain.model.ConnectorStatus
import com.evcharger.kiosk.domain.model.ConnectorType
import com.evcharger.kiosk.domain.model.Location
import com.evcharger.kiosk.domain.model.OperatingHours
import java.time.Instant
import java.time.LocalTime

fun ChargerDto.toEntity(): Charger = Charger(
    id = chargerId,
    name = name,
    location = location.toEntity(),
    status = status.toChargerStatus(),
    connectors = connectors.map { it.toEntity() },
    operatingHours = operatingHours.toEntity(),
    lastUpdated = Instant.parse(updatedAt)
)

fun LocationDto.toEntity(): Location = Location(
    address = address,
    latitude = latitude,
    longitude = longitude
)

fun ConnectorDto.toEntity(): Connector = Connector(
    id = connectorId,
    chargerId = chargerId,
    type = type.toConnectorType(),
    powerKw = powerKw,
    status = status.toConnectorStatus(),
    currentSession = null
)

fun OperatingHoursDto.toEntity(): OperatingHours = OperatingHours(
    is24Hours = is24Hours,
    openTime = openTime?.let { LocalTime.parse(it) },
    closeTime = closeTime?.let { LocalTime.parse(it) }
)

fun String.toChargerStatus(): ChargerStatus = when (this.uppercase()) {
    "AVAILABLE" -> ChargerStatus.AVAILABLE
    "IN_USE" -> ChargerStatus.IN_USE
    "MAINTENANCE" -> ChargerStatus.MAINTENANCE
    "OFFLINE" -> ChargerStatus.OFFLINE
    "FAULT" -> ChargerStatus.FAULT
    else -> ChargerStatus.OFFLINE
}

fun String.toConnectorType(): ConnectorType = when (this.uppercase()) {
    "AC_SINGLE_PHASE" -> ConnectorType.AC_SINGLE_PHASE
    "AC_THREE_PHASE" -> ConnectorType.AC_THREE_PHASE
    "DC_CHADEMO" -> ConnectorType.DC_CHADEMO
    "DC_COMBO" -> ConnectorType.DC_COMBO
    "DC_GB_T" -> ConnectorType.DC_GB_T
    else -> ConnectorType.AC_THREE_PHASE
}

fun String.toConnectorStatus(): ConnectorStatus = when (this.uppercase()) {
    "AVAILABLE" -> ConnectorStatus.AVAILABLE
    "PREPARING" -> ConnectorStatus.PREPARING
    "CHARGING" -> ConnectorStatus.CHARGING
    "SUSPENDED" -> ConnectorStatus.SUSPENDED
    "FINISHING" -> ConnectorStatus.FINISHING
    "RESERVED" -> ConnectorStatus.RESERVED
    "UNAVAILABLE" -> ConnectorStatus.UNAVAILABLE
    "FAULT" -> ConnectorStatus.FAULT
    else -> ConnectorStatus.UNAVAILABLE
}

fun ChargerStatus.toDto(): String = name.lowercase()
fun ConnectorType.toDto(): String = name.lowercase()
fun ConnectorStatus.toDto(): String = name.lowercase()
