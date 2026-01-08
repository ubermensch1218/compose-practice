package com.evcharger.kiosk.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChargerDto(
    @SerialName("charger_id") val chargerId: String,
    @SerialName("name") val name: String,
    @SerialName("location") val location: LocationDto,
    @SerialName("status") val status: String,
    @SerialName("connectors") val connectors: List<ConnectorDto>,
    @SerialName("operating_hours") val operatingHours: OperatingHoursDto,
    @SerialName("updated_at") val updatedAt: String
)

@Serializable
data class LocationDto(
    @SerialName("address") val address: String,
    @SerialName("lat") val latitude: Double,
    @SerialName("lng") val longitude: Double
)

@Serializable
data class ConnectorDto(
    @SerialName("connector_id") val connectorId: String,
    @SerialName("charger_id") val chargerId: String,
    @SerialName("type") val type: String,
    @SerialName("power_kw") val powerKw: Double,
    @SerialName("status") val status: String
)

@Serializable
data class OperatingHoursDto(
    @SerialName("is_24_hours") val is24Hours: Boolean,
    @SerialName("open_time") val openTime: String?,
    @SerialName("close_time") val closeTime: String?
)

@Serializable
data class ChargerStatusDto(
    @SerialName("charger_id") val chargerId: String,
    @SerialName("status") val status: String,
    @SerialName("updated_at") val updatedAt: String
)

@Serializable
data class ConnectorStatusDto(
    @SerialName("connector_id") val connectorId: String,
    @SerialName("status") val status: String,
    @SerialName("updated_at") val updatedAt: String
)
