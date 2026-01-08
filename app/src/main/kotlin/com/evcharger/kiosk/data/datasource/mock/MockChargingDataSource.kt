package com.evcharger.kiosk.data.datasource.mock

import com.evcharger.kiosk.domain.model.ChargeOption
import com.evcharger.kiosk.domain.model.ChargingSession
import com.evcharger.kiosk.domain.model.ChargingSessionStatus
import com.evcharger.kiosk.domain.model.ConnectorStatus
import com.evcharger.kiosk.domain.model.Money
import com.evcharger.kiosk.domain.model.PaymentStatus
import com.evcharger.kiosk.domain.model.RealTimeChargingData
import com.evcharger.kiosk.domain.repository.StartChargingRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.time.Duration
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockChargingDataSource @Inject constructor(
    private val chargerDataSource: MockChargerDataSource
) {

    private val sessions = mutableMapOf<String, MutableStateFlow<ChargingSession>>()
    private val history = mutableListOf<ChargingSession>()

    suspend fun startSession(request: StartChargingRequest): ChargingSession {
        val sessionId = "SES-${UUID.randomUUID().toString().take(8).uppercase()}"
        val session = ChargingSession(
            id = sessionId,
            chargerId = "CHG-2024-001",
            connectorId = request.connectorId,
            userId = request.userId,
            startTime = Instant.now(),
            endTime = null,
            status = ChargingSessionStatus.STARTING,
            meterStart = 0.0,
            meterEnd = null,
            energyDelivered = 0.0,
            cost = null,
            paymentStatus = PaymentStatus.AUTHORIZED
        )

        sessions[sessionId] = MutableStateFlow(session)
        chargerDataSource.updateConnectorStatus(request.connectorId, ConnectorStatus.PREPARING)

        delay(2000)

        val chargingSession = session.copy(status = ChargingSessionStatus.IN_PROGRESS)
        sessions[sessionId]?.value = chargingSession
        chargerDataSource.updateConnectorStatus(request.connectorId, ConnectorStatus.CHARGING)

        return chargingSession
    }

    suspend fun stopSession(sessionId: String): ChargingSession {
        val sessionFlow = sessions[sessionId]
            ?: throw NoSuchElementException("Session not found: $sessionId")

        val currentSession = sessionFlow.value
        val stoppingSession = currentSession.copy(status = ChargingSessionStatus.STOPPING)
        sessionFlow.value = stoppingSession

        chargerDataSource.updateConnectorStatus(currentSession.connectorId, ConnectorStatus.FINISHING)

        delay(1000)

        val completedSession = currentSession.copy(
            status = ChargingSessionStatus.COMPLETED,
            endTime = Instant.now(),
            meterEnd = currentSession.meterStart + currentSession.energyDelivered,
            cost = Money.of((currentSession.energyDelivered * 292.9).toLong()),
            paymentStatus = PaymentStatus.CAPTURED
        )

        sessionFlow.value = completedSession
        history.add(0, completedSession)
        chargerDataSource.updateConnectorStatus(currentSession.connectorId, ConnectorStatus.AVAILABLE)

        return completedSession
    }

    fun getCurrentSession(connectorId: String): ChargingSession? =
        sessions.values
            .map { it.value }
            .find { it.connectorId == connectorId && it.isActive }

    fun observeSession(sessionId: String): Flow<ChargingSession> =
        sessions[sessionId]
            ?: throw NoSuchElementException("Session not found: $sessionId")

    fun observeRealTimeData(sessionId: String): Flow<RealTimeChargingData> = flow {
        val sessionFlow = sessions[sessionId]
            ?: throw NoSuchElementException("Session not found: $sessionId")

        var energyDelivered = 0.0
        val powerKw = 6.8

        while (true) {
            val session = sessionFlow.value
            if (!session.isActive) break

            energyDelivered += powerKw / 3600.0 * 2
            val updatedSession = session.copy(energyDelivered = energyDelivered)
            sessions[sessionId]?.value = updatedSession

            emit(
                RealTimeChargingData(
                    sessionId = sessionId,
                    timestamp = Instant.now(),
                    energyDelivered = energyDelivered,
                    currentPower = powerKw,
                    voltage = 220.0,
                    current = powerKw * 1000 / 220,
                    batteryLevel = minOf(100, (energyDelivered / 50 * 100).toInt() + 35),
                    estimatedRemainingTime = Duration.ofMinutes(((50 - energyDelivered) / powerKw * 60).toLong()),
                    estimatedCost = Money.of((energyDelivered * 292.9).toLong())
                )
            )

            delay(2000)
        }
    }

    fun getHistory(userId: String, limit: Int, offset: Int): List<ChargingSession> =
        history
            .filter { it.userId == userId || userId == "guest" }
            .drop(offset)
            .take(limit)
}
