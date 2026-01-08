package com.evcharger.kiosk.presentation.user.idle

import com.evcharger.kiosk.domain.model.ChargerStatus
import com.evcharger.kiosk.domain.model.Connector
import java.time.LocalDateTime

sealed interface IdleUiState {

    data object Loading : IdleUiState

    data class Ready(
        val chargerStatus: ChargerStatus,
        val connectors: List<Connector>,
        val currentTime: LocalDateTime,
        val chargerId: String
    ) : IdleUiState

    data class Unavailable(
        val reason: String,
        val chargerId: String
    ) : IdleUiState
}
