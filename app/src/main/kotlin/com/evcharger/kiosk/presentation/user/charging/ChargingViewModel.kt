package com.evcharger.kiosk.presentation.user.charging

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.evcharger.kiosk.domain.model.Money
import com.evcharger.kiosk.domain.repository.ChargingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.Instant
import javax.inject.Inject

@HiltViewModel
class ChargingViewModel @Inject constructor(
    private val chargingRepository: ChargingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ChargingUiState>(ChargingUiState.Loading)
    val uiState: StateFlow<ChargingUiState> = _uiState.asStateFlow()

    private var sessionStartTime: Instant? = null

    fun observeSession(sessionId: String) {
        viewModelScope.launch {
            chargingRepository.observeRealTimeData(sessionId)
                .catch { e ->
                    _uiState.value = ChargingUiState.Error(e.message ?: "알 수 없는 오류")
                }
                .collect { data ->
                    if (sessionStartTime == null) {
                        sessionStartTime = Instant.now()
                    }

                    val session = chargingRepository.observeSession(sessionId)
                    chargingRepository.observeSession(sessionId).collect { currentSession ->
                        val elapsed = Duration.between(sessionStartTime, Instant.now())
                        _uiState.value = ChargingUiState.Charging(
                            session = currentSession,
                            energyDelivered = data.energyDelivered,
                            currentPower = data.currentPower,
                            batteryLevel = data.batteryLevel,
                            elapsedTime = elapsed,
                            estimatedRemainingTime = data.estimatedRemainingTime,
                            estimatedCost = data.estimatedCost
                        )
                    }
                }
        }
    }

    fun stopCharging(sessionId: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            chargingRepository.stopCharging(sessionId)
                .onSuccess {
                    delay(500)
                    onComplete()
                }
                .onFailure { e ->
                    _uiState.value = ChargingUiState.Error(e.message ?: "충전 종료 실패")
                }
        }
    }
}
