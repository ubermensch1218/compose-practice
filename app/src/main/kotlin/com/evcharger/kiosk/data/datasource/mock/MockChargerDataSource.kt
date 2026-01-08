package com.evcharger.kiosk.data.datasource.mock

import com.evcharger.kiosk.domain.model.Charger
import com.evcharger.kiosk.domain.model.ChargerStatus
import com.evcharger.kiosk.domain.model.Connector
import com.evcharger.kiosk.domain.model.ConnectorStatus
import com.evcharger.kiosk.domain.model.ConnectorType
import com.evcharger.kiosk.domain.model.Location
import com.evcharger.kiosk.domain.model.OperatingHours
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockChargerDataSource @Inject constructor() {

    private val mockCharger = Charger(
        id = "CHG-2024-001",
        name = "강남 테헤란로 충전소",
        location = Location(
            address = "서울시 강남구 테헤란로 123",
            latitude = 37.5012,
            longitude = 127.0396
        ),
        status = ChargerStatus.AVAILABLE,
        connectors = listOf(
            Connector(
                id = "CON-001",
                chargerId = "CHG-2024-001",
                type = ConnectorType.AC_THREE_PHASE,
                powerKw = 7.0,
                status = ConnectorStatus.AVAILABLE,
                currentSession = null
            ),
            Connector(
                id = "CON-002",
                chargerId = "CHG-2024-001",
                type = ConnectorType.DC_COMBO,
                powerKw = 50.0,
                status = ConnectorStatus.AVAILABLE,
                currentSession = null
            )
        ),
        operatingHours = OperatingHours(
            is24Hours = true,
            openTime = null,
            closeTime = null
        ),
        lastUpdated = Instant.now()
    )

    private val _chargerStatus = MutableStateFlow(ChargerStatus.AVAILABLE)
    private val _connectors = MutableStateFlow(mockCharger.connectors)

    fun getCharger(): Charger = mockCharger.copy(
        status = _chargerStatus.value,
        connectors = _connectors.value
    )

    fun getConnector(connectorId: String): Connector? =
        _connectors.value.find { it.id == connectorId }

    fun observeChargerStatus(): Flow<ChargerStatus> = _chargerStatus.asStateFlow()

    fun observeConnectors(): Flow<List<Connector>> = _connectors.asStateFlow()

    fun observeConnectorStatus(connectorId: String): Flow<ConnectorStatus> = flow {
        while (true) {
            val connector = _connectors.value.find { it.id == connectorId }
            emit(connector?.status ?: ConnectorStatus.UNAVAILABLE)
            delay(5000)
        }
    }

    fun updateConnectorStatus(connectorId: String, status: ConnectorStatus) {
        _connectors.value = _connectors.value.map { connector ->
            if (connector.id == connectorId) connector.copy(status = status)
            else connector
        }
        updateChargerStatusFromConnectors()
    }

    private fun updateChargerStatusFromConnectors() {
        val connectors = _connectors.value
        _chargerStatus.value = when {
            connectors.all { it.status == ConnectorStatus.FAULT } -> ChargerStatus.FAULT
            connectors.any { it.status == ConnectorStatus.CHARGING } -> ChargerStatus.IN_USE
            connectors.any { it.status == ConnectorStatus.AVAILABLE } -> ChargerStatus.AVAILABLE
            else -> ChargerStatus.IN_USE
        }
    }
}
