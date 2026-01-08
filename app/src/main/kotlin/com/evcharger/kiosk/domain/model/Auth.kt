package com.evcharger.kiosk.domain.model

import java.time.Instant

data class QrAuthSession(
    val sessionId: String,
    val qrCodeData: String,
    val expiresAt: Instant
) {
    fun isExpired(now: Instant = Instant.now()): Boolean = now.isAfter(expiresAt)
}

enum class QrAuthStatus {
    PENDING,
    SCANNED,
    AUTHENTICATED,
    EXPIRED,
    FAILED
}

enum class AuthMethod {
    MEMBER_CARD,
    CREDIT_CARD,
    QR_CODE,
    GUEST
}
