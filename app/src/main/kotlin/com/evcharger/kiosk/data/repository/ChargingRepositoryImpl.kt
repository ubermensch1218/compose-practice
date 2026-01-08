package com.evcharger.kiosk.data.repository

import com.evcharger.kiosk.data.datasource.mock.MockChargingDataSource
import com.evcharger.kiosk.domain.model.ChargingSession
import com.evcharger.kiosk.domain.model.RealTimeChargingData
import com.evcharger.kiosk.domain.repository.ChargingRepository
import com.evcharger.kiosk.domain.repository.StartChargingRequest
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChargingRepositoryImpl @Inject constructor(
    private val dataSource: MockChargingDataSource
) : ChargingRepository {

    override suspend fun startCharging(request: StartChargingRequest): Result<ChargingSession> =
        runCatching {
            dataSource.startSession(request)
        }

    override suspend fun stopCharging(sessionId: String): Result<ChargingSession> = runCatching {
        dataSource.stopSession(sessionId)
    }

    override suspend fun getCurrentSession(connectorId: String): Result<ChargingSession?> =
        runCatching {
            dataSource.getCurrentSession(connectorId)
        }

    override fun observeSession(sessionId: String): Flow<ChargingSession> =
        dataSource.observeSession(sessionId)

    override fun observeRealTimeData(sessionId: String): Flow<RealTimeChargingData> =
        dataSource.observeRealTimeData(sessionId)

    override suspend fun getChargingHistory(
        userId: String,
        limit: Int,
        offset: Int
    ): Result<List<ChargingSession>> = runCatching {
        dataSource.getHistory(userId, limit, offset)
    }
}
