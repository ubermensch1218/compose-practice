package com.evcharger.kiosk.domain.repository

import com.evcharger.kiosk.domain.model.ChargeOption
import com.evcharger.kiosk.domain.model.Money
import com.evcharger.kiosk.domain.model.PaymentAuthorization
import com.evcharger.kiosk.domain.model.PaymentEstimate
import com.evcharger.kiosk.domain.model.PaymentMethod
import com.evcharger.kiosk.domain.model.PaymentResult
import com.evcharger.kiosk.domain.model.Receipt
import com.evcharger.kiosk.domain.model.ReceiptMethod
import com.evcharger.kiosk.domain.model.User

interface PaymentRepository {

    suspend fun calculateEstimate(
        connectorId: String,
        chargeOption: ChargeOption,
        user: User?
    ): Result<PaymentEstimate>

    suspend fun authorizePayment(request: PaymentAuthRequest): Result<PaymentAuthorization>

    suspend fun capturePayment(
        authorizationId: String,
        finalAmount: Money
    ): Result<PaymentResult>

    suspend fun cancelPayment(authorizationId: String): Result<Unit>

    suspend fun issueReceipt(
        sessionId: String,
        method: ReceiptMethod
    ): Result<Receipt>
}

data class PaymentAuthRequest(
    val userId: String?,
    val amount: Money,
    val paymentMethod: PaymentMethod
)
