package com.evcharger.kiosk.domain.model

import java.time.Duration
import java.time.Instant

data class PaymentEstimate(
    val chargeAmount: Money,
    val discount: Money,
    val totalAmount: Money,
    val estimatedEnergy: Double,
    val estimatedDuration: Duration
)

data class PaymentAuthorization(
    val id: String,
    val amount: Money,
    val expiresAt: Instant
) {
    fun isExpired(now: Instant = Instant.now()): Boolean = now.isAfter(expiresAt)
}

data class PaymentResult(
    val transactionId: String,
    val amount: Money,
    val paymentMethod: String,
    val timestamp: Instant
)

sealed interface PaymentMethod {
    data class CreditCard(val authData: EncryptedCardData) : PaymentMethod
    data class MemberCard(val cardId: String) : PaymentMethod
    data class Mobile(val phoneNumber: String) : PaymentMethod
}

data class EncryptedCardData(
    val encryptedPan: String,
    val encryptedExpiry: String,
    val encryptedCvv: String
)

sealed interface ReceiptMethod {
    data object Print : ReceiptMethod
    data class Email(val email: String) : ReceiptMethod
    data class Sms(val phoneNumber: String) : ReceiptMethod
}

data class Receipt(
    val id: String,
    val sessionId: String,
    val content: String,
    val issuedAt: Instant
)
