package com.evcharger.kiosk.domain.usecase.charging

import com.evcharger.kiosk.domain.model.ChargeOption
import com.evcharger.kiosk.domain.model.ChargingSession
import com.evcharger.kiosk.domain.model.PaymentAuthorization
import com.evcharger.kiosk.domain.model.PaymentEstimate
import com.evcharger.kiosk.domain.model.RealTimeChargingData
import com.evcharger.kiosk.domain.model.User
import kotlinx.coroutines.flow.Flow

interface StartChargingUseCase {
    suspend operator fun invoke(
        connectorId: String,
        userId: String?,
        chargeOption: ChargeOption,
        paymentAuthorization: PaymentAuthorization?
    ): Result<ChargingSession>
}

interface StopChargingUseCase {
    suspend operator fun invoke(sessionId: String): Result<ChargingSession>
}

interface GetChargingStatusUseCase {
    operator fun invoke(sessionId: String): Flow<ChargingSession>
}

interface GetRealTimeDataUseCase {
    operator fun invoke(sessionId: String): Flow<RealTimeChargingData>
}

interface GetChargingHistoryUseCase {
    suspend operator fun invoke(
        userId: String,
        page: Int = 0,
        pageSize: Int = 20
    ): Result<List<ChargingSession>>
}

interface CalculateChargingEstimateUseCase {
    suspend operator fun invoke(
        connectorId: String,
        chargeOption: ChargeOption,
        user: User?
    ): Result<PaymentEstimate>
}
