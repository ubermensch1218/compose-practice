package com.evcharger.kiosk.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    @SerialName("user_id") val userId: String,
    @SerialName("type") val type: String,
    @SerialName("name") val name: String?,
    @SerialName("phone") val phoneNumber: String?,
    @SerialName("membership") val membershipLevel: String?,
    @SerialName("discount_rate") val discountRate: Double
)

@Serializable
data class QrAuthSessionDto(
    @SerialName("session_id") val sessionId: String,
    @SerialName("qr_data") val qrData: String,
    @SerialName("expires_at") val expiresAt: String
)

@Serializable
data class QrAuthStatusDto(
    @SerialName("session_id") val sessionId: String,
    @SerialName("status") val status: String,
    @SerialName("user") val user: UserDto?
)

@Serializable
data class EncryptedCardDataDto(
    @SerialName("pan") val encryptedPan: String,
    @SerialName("expiry") val encryptedExpiry: String,
    @SerialName("cvv") val encryptedCvv: String
)
