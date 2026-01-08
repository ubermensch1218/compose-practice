package com.evcharger.kiosk.presentation.user.charging

import com.evcharger.kiosk.domain.model.ChargingSession
import com.evcharger.kiosk.domain.model.Money
import java.time.Duration

sealed interface ChargingUiState {

    data object Loading : ChargingUiState

    data class Charging(
        val session: ChargingSession,
        val energyDelivered: Double,
        val currentPower: Double,
        val batteryLevel: Int?,
        val elapsedTime: Duration,
        val estimatedRemainingTime: Duration?,
        val estimatedCost: Money
    ) : ChargingUiState

    data class Error(
        val message: String
    ) : ChargingUiState
}
