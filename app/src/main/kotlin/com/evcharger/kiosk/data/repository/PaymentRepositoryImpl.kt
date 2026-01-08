package com.evcharger.kiosk.data.repository

import com.evcharger.kiosk.data.datasource.mock.MockPaymentDataSource
import com.evcharger.kiosk.domain.model.ChargeOption
import com.evcharger.kiosk.domain.model.Money
import com.evcharger.kiosk.domain.model.PaymentAuthorization
import com.evcharger.kiosk.domain.model.PaymentEstimate
import com.evcharger.kiosk.domain.model.PaymentResult
import com.evcharger.kiosk.domain.model.Receipt
import com.evcharger.kiosk.domain.model.ReceiptMethod
import com.evcharger.kiosk.domain.model.User
import com.evcharger.kiosk.domain.repository.PaymentAuthRequest
import com.evcharger.kiosk.domain.repository.PaymentRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaymentRepositoryImpl @Inject constructor(
    private val dataSource: MockPaymentDataSource
) : PaymentRepository {

    override suspend fun calculateEstimate(
        connectorId: String,
        chargeOption: ChargeOption,
        user: User?
    ): Result<PaymentEstimate> = runCatching {
        dataSource.calculateEstimate(connectorId, chargeOption, user)
    }

    override suspend fun authorizePayment(request: PaymentAuthRequest): Result<PaymentAuthorization> =
        runCatching {
            dataSource.authorizePayment(request)
        }

    override suspend fun capturePayment(
        authorizationId: String,
        finalAmount: Money
    ): Result<PaymentResult> = runCatching {
        dataSource.capturePayment(authorizationId, finalAmount)
    }

    override suspend fun cancelPayment(authorizationId: String): Result<Unit> = runCatching {
        dataSource.cancelPayment(authorizationId)
    }

    override suspend fun issueReceipt(
        sessionId: String,
        method: ReceiptMethod
    ): Result<Receipt> = runCatching {
        dataSource.issueReceipt(sessionId, method)
    }
}
