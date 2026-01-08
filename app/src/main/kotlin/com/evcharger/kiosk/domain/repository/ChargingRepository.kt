package com.evcharger.kiosk.domain.repository

import com.evcharger.kiosk.domain.model.ChargeOption
import com.evcharger.kiosk.domain.model.ChargingSession
import com.evcharger.kiosk.domain.model.PaymentMethod
import com.evcharger.kiosk.domain.model.RealTimeChargingData
import kotlinx.coroutines.flow.Flow

interface ChargingRepository {

    suspend fun startCharging(request: StartChargingRequest): Result<ChargingSession>

    suspend fun stopCharging(sessionId: String): Result<ChargingSession>

    suspend fun getCurrentSession(connectorId: String): Result<ChargingSession?>

    fun observeSession(sessionId: String): Flow<ChargingSession>

    fun observeRealTimeData(sessionId: String): Flow<RealTimeChargingData>

    suspend fun getChargingHistory(
        userId: String,
        limit: Int = 20,
        offset: Int = 0
    ): Result<List<ChargingSession>>
}

data class StartChargingRequest(
    val connectorId: String,
    val userId: String?,
    val chargeOption: ChargeOption,
    val paymentMethod: PaymentMethod?
)
