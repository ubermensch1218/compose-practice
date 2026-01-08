package com.evcharger.kiosk.presentation.user.idle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.evcharger.kiosk.domain.model.ChargerStatus
import com.evcharger.kiosk.domain.repository.ChargerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject

@HiltViewModel
class IdleViewModel @Inject constructor(
    private val chargerRepository: ChargerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<IdleUiState>(IdleUiState.Loading)
    val uiState: StateFlow<IdleUiState> = _uiState.asStateFlow()

    init {
        loadChargerData()
        startTimeUpdater()
    }

    private fun loadChargerData() {
        viewModelScope.launch {
            chargerRepository.getCharger()
                .onSuccess { charger ->
                    _uiState.value = IdleUiState.Ready(
                        chargerStatus = charger.status,
                        connectors = charger.connectors,
                        currentTime = LocalDateTime.now(),
                        chargerId = charger.id
                    )
                }
                .onFailure { error ->
                    _uiState.value = IdleUiState.Unavailable(
                        reason = error.message ?: "알 수 없는 오류",
                        chargerId = "N/A"
                    )
                }
        }

        viewModelScope.launch {
            chargerRepository.observeConnectors().collect { connectors ->
                val current = _uiState.value
                if (current is IdleUiState.Ready) {
                    val hasAvailable = connectors.any { it.isAvailable }
                    _uiState.value = current.copy(
                        connectors = connectors,
                        chargerStatus = if (hasAvailable) ChargerStatus.AVAILABLE else ChargerStatus.IN_USE
                    )
                }
            }
        }
    }

    private fun startTimeUpdater() {
        viewModelScope.launch {
            while (true) {
                delay(1000)
                val current = _uiState.value
                if (current is IdleUiState.Ready) {
                    _uiState.value = current.copy(currentTime = LocalDateTime.now())
                }
            }
        }
    }

    fun refresh() {
        loadChargerData()
    }
}
