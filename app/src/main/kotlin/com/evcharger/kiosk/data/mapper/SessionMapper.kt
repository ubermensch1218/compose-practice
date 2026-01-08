package com.evcharger.kiosk.data.mapper

import com.evcharger.kiosk.data.dto.ChargeOptionDto
import com.evcharger.kiosk.data.dto.ChargingSessionDto
import com.evcharger.kiosk.data.dto.MeterValueDto
import com.evcharger.kiosk.domain.model.ChargeOption
import com.evcharger.kiosk.domain.model.ChargingSession
import com.evcharger.kiosk.domain.model.ChargingSessionStatus
import com.evcharger.kiosk.domain.model.Money
import com.evcharger.kiosk.domain.model.PaymentStatus
import com.evcharger.kiosk.domain.model.RealTimeChargingData
import java.time.Instant

fun ChargingSessionDto.toEntity(): ChargingSession = ChargingSession(
    id = sessionId,
    chargerId = chargerId,
    connectorId = connectorId,
    userId = userId,
    startTime = Instant.parse(startTime),
    endTime = endTime?.let { Instant.parse(it) },
    status = status.toSessionStatus(),
    meterStart = meterStart,
    meterEnd = meterEnd,
    energyDelivered = energyKwh,
    cost = cost?.let { Money.of(it) },
    paymentStatus = paymentStatus?.toPaymentStatus()
)

fun MeterValueDto.toEntity(): RealTimeChargingData = RealTimeChargingData(
    sessionId = sessionId,
    timestamp = Instant.parse(timestamp),
    energyDelivered = energyKwh,
    currentPower = powerKw,
    voltage = voltage,
    current = current,
    batteryLevel = stateOfCharge,
    estimatedRemainingTime = null,
    estimatedCost = Money.ZERO
)

fun String.toSessionStatus(): ChargingSessionStatus = when (this.uppercase()) {
    "STARTING" -> ChargingSessionStatus.STARTING
    "IN_PROGRESS" -> ChargingSessionStatus.IN_PROGRESS
    "STOPPING" -> ChargingSessionStatus.STOPPING
    "COMPLETED" -> ChargingSessionStatus.COMPLETED
    "FAILED" -> ChargingSessionStatus.FAILED
    "CANCELLED" -> ChargingSessionStatus.CANCELLED
    else -> ChargingSessionStatus.FAILED
}

fun String.toPaymentStatus(): PaymentStatus = when (this.uppercase()) {
    "PENDING" -> PaymentStatus.PENDING
    "AUTHORIZED" -> PaymentStatus.AUTHORIZED
    "CAPTURED" -> PaymentStatus.CAPTURED
    "REFUNDED" -> PaymentStatus.REFUNDED
    "FAILED" -> PaymentStatus.FAILED
    else -> PaymentStatus.FAILED
}

fun ChargeOption.toDto(): ChargeOptionDto = when (this) {
    is ChargeOption.FullCharge -> ChargeOptionDto("full", null)
    is ChargeOption.ByAmount -> ChargeOptionDto("amount", amount.value.toDouble())
    is ChargeOption.ByDuration -> ChargeOptionDto("duration", duration.seconds.toDouble())
    is ChargeOption.ByEnergy -> ChargeOptionDto("energy", energyKwh)
}
