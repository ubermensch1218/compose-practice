package com.evcharger.kiosk.data.datasource.mock

import com.evcharger.kiosk.domain.model.ChargeOption
import com.evcharger.kiosk.domain.model.Money
import com.evcharger.kiosk.domain.model.PaymentAuthorization
import com.evcharger.kiosk.domain.model.PaymentEstimate
import com.evcharger.kiosk.domain.model.PaymentResult
import com.evcharger.kiosk.domain.model.Receipt
import com.evcharger.kiosk.domain.model.ReceiptMethod
import com.evcharger.kiosk.domain.model.User
import com.evcharger.kiosk.domain.repository.PaymentAuthRequest
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockPaymentDataSource @Inject constructor(
    private val chargerDataSource: MockChargerDataSource
) {

    private val authorizations = mutableMapOf<String, PaymentAuthorization>()

    suspend fun calculateEstimate(
        connectorId: String,
        chargeOption: ChargeOption,
        user: User?
    ): PaymentEstimate {
        delay(500)

        val connector = chargerDataSource.getConnector(connectorId)
            ?: throw NoSuchElementException("Connector not found")

        val baseRatePerKwh = if (connector.type.isAc) 292.9 else 347.2

        val (estimatedEnergy, estimatedDuration) = when (chargeOption) {
            is ChargeOption.FullCharge -> {
                val energy = 50.0
                val duration = Duration.ofHours((energy / connector.powerKw).toLong())
                energy to duration
            }
            is ChargeOption.ByAmount -> {
                val energy = chargeOption.amount.value / baseRatePerKwh
                val duration = Duration.ofHours((energy / connector.powerKw).toLong())
                energy to duration
            }
            is ChargeOption.ByDuration -> {
                val energy = connector.powerKw * chargeOption.duration.toHours()
                chargeOption.duration to energy.let { e ->
                    e to chargeOption.duration
                }.second
            }
            is ChargeOption.ByEnergy -> {
                val duration = Duration.ofHours((chargeOption.energyKwh / connector.powerKw).toLong())
                chargeOption.energyKwh to duration
            }
        }

        val chargeAmount = Money.of((estimatedEnergy * baseRatePerKwh).toLong())
        val discountRate = user?.discountRate ?: 0.0
        val discount = chargeAmount * discountRate
        val totalAmount = chargeAmount - discount

        return PaymentEstimate(
            chargeAmount = chargeAmount,
            discount = discount,
            totalAmount = totalAmount,
            estimatedEnergy = estimatedEnergy,
            estimatedDuration = estimatedDuration
        )
    }

    suspend fun authorizePayment(request: PaymentAuthRequest): PaymentAuthorization {
        delay(1500)

        val authId = "AUTH-${UUID.randomUUID().toString().take(8).uppercase()}"
        val authorization = PaymentAuthorization(
            id = authId,
            amount = request.amount,
            expiresAt = Instant.now().plusSeconds(300)
        )

        authorizations[authId] = authorization
        return authorization
    }

    suspend fun capturePayment(authorizationId: String, finalAmount: Money): PaymentResult {
        delay(1000)

        val authorization = authorizations[authorizationId]
            ?: throw NoSuchElementException("Authorization not found")

        authorizations.remove(authorizationId)

        return PaymentResult(
            transactionId = "TXN-${UUID.randomUUID().toString().take(8).uppercase()}",
            amount = finalAmount,
            paymentMethod = "신용카드 ****1234",
            timestamp = Instant.now()
        )
    }

    suspend fun cancelPayment(authorizationId: String) {
        delay(500)
        authorizations.remove(authorizationId)
    }

    suspend fun issueReceipt(sessionId: String, method: ReceiptMethod): Receipt {
        delay(500)

        val receiptContent = buildReceiptContent(sessionId)

        return Receipt(
            id = "RCP-${UUID.randomUUID().toString().take(8).uppercase()}",
            sessionId = sessionId,
            content = receiptContent,
            issuedAt = Instant.now()
        )
    }

    private fun buildReceiptContent(sessionId: String): String = """
        ================================
              EV Charger Kiosk
               충전 영수증
        ================================
        
        충전소: 강남 테헤란로 충전소
        세션 ID: $sessionId
        
        충전량: 15.2 kWh
        충전시간: 2시간 10분
        
        충전요금: ₩18,500
        할인금액: -₩1,850
        --------------------------------
        결제금액: ₩16,650
        
        결제수단: 신용카드 ****1234
        
        감사합니다.
        ================================
    """.trimIndent()
}
