package com.evcharger.kiosk.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PaymentEstimateDto(
    @SerialName("charge_amount") val chargeAmount: Long,
    @SerialName("discount") val discount: Long,
    @SerialName("total") val totalAmount: Long,
    @SerialName("estimated_energy") val estimatedEnergy: Double,
    @SerialName("estimated_duration_sec") val estimatedDurationSec: Long
)

@Serializable
data class PaymentAuthRequestDto(
    @SerialName("user_id") val userId: String?,
    @SerialName("amount") val amount: Long,
    @SerialName("method") val method: PaymentMethodDto
)

@Serializable
data class PaymentMethodDto(
    @SerialName("type") val type: String,
    @SerialName("data") val data: String
)

@Serializable
data class PaymentAuthDto(
    @SerialName("auth_id") val authId: String,
    @SerialName("amount") val amount: Long,
    @SerialName("expires_at") val expiresAt: String
)

@Serializable
data class PaymentResultDto(
    @SerialName("transaction_id") val transactionId: String,
    @SerialName("amount") val amount: Long,
    @SerialName("method") val paymentMethod: String,
    @SerialName("timestamp") val timestamp: String
)

@Serializable
data class ReceiptDto(
    @SerialName("receipt_id") val receiptId: String,
    @SerialName("session_id") val sessionId: String,
    @SerialName("content") val content: String,
    @SerialName("issued_at") val issuedAt: String
)
