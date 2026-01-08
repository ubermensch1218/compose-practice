package com.evcharger.kiosk.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChargingSessionDto(
    @SerialName("session_id") val sessionId: String,
    @SerialName("charger_id") val chargerId: String,
    @SerialName("connector_id") val connectorId: String,
    @SerialName("user_id") val userId: String?,
    @SerialName("start_time") val startTime: String,
    @SerialName("end_time") val endTime: String?,
    @SerialName("status") val status: String,
    @SerialName("meter_start") val meterStart: Double,
    @SerialName("meter_end") val meterEnd: Double?,
    @SerialName("energy_kwh") val energyKwh: Double,
    @SerialName("cost") val cost: Long?,
    @SerialName("payment_status") val paymentStatus: String?
)

@Serializable
data class MeterValueDto(
    @SerialName("session_id") val sessionId: String,
    @SerialName("timestamp") val timestamp: String,
    @SerialName("energy_kwh") val energyKwh: Double,
    @SerialName("power_kw") val powerKw: Double,
    @SerialName("voltage") val voltage: Double,
    @SerialName("current") val current: Double,
    @SerialName("soc") val stateOfCharge: Int?
)

@Serializable
data class StartSessionRequestDto(
    @SerialName("connector_id") val connectorId: String,
    @SerialName("user_id") val userId: String?,
    @SerialName("charge_option") val chargeOption: ChargeOptionDto,
    @SerialName("payment_auth_id") val paymentAuthId: String?
)

@Serializable
data class ChargeOptionDto(
    @SerialName("type") val type: String,
    @SerialName("value") val value: Double?
)
