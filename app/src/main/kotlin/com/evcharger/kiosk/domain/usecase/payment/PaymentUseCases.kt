package com.evcharger.kiosk.domain.usecase.payment

import com.evcharger.kiosk.domain.model.Money
import com.evcharger.kiosk.domain.model.PaymentAuthorization
import com.evcharger.kiosk.domain.model.PaymentMethod
import com.evcharger.kiosk.domain.model.PaymentResult
import com.evcharger.kiosk.domain.model.Receipt
import com.evcharger.kiosk.domain.model.ReceiptMethod

interface AuthorizePaymentUseCase {
    suspend operator fun invoke(
        userId: String?,
        amount: Money,
        paymentMethod: PaymentMethod
    ): Result<PaymentAuthorization>
}

interface CapturePaymentUseCase {
    suspend operator fun invoke(
        authorizationId: String,
        finalAmount: Money
    ): Result<PaymentResult>
}

interface CancelPaymentUseCase {
    suspend operator fun invoke(authorizationId: String): Result<Unit>
}

interface IssueReceiptUseCase {
    suspend operator fun invoke(
        sessionId: String,
        method: ReceiptMethod
    ): Result<Receipt>
}
