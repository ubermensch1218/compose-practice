package com.evcharger.kiosk.data.mapper

import com.evcharger.kiosk.data.dto.QrAuthSessionDto
import com.evcharger.kiosk.data.dto.UserDto
import com.evcharger.kiosk.domain.model.MembershipLevel
import com.evcharger.kiosk.domain.model.QrAuthSession
import com.evcharger.kiosk.domain.model.QrAuthStatus
import com.evcharger.kiosk.domain.model.User
import com.evcharger.kiosk.domain.model.UserType
import java.time.Instant

fun UserDto.toEntity(): User = User(
    id = userId,
    type = type.toUserType(),
    name = name,
    phoneNumber = phoneNumber,
    membershipLevel = membershipLevel?.toMembershipLevel(),
    discountRate = discountRate
)

fun QrAuthSessionDto.toEntity(): QrAuthSession = QrAuthSession(
    sessionId = sessionId,
    qrCodeData = qrData,
    expiresAt = Instant.parse(expiresAt)
)

fun String.toUserType(): UserType = when (this.uppercase()) {
    "MEMBER" -> UserType.MEMBER
    "GUEST" -> UserType.GUEST
    "ADMIN" -> UserType.ADMIN
    else -> UserType.GUEST
}

fun String.toMembershipLevel(): MembershipLevel = when (this.uppercase()) {
    "BASIC" -> MembershipLevel.BASIC
    "PREMIUM" -> MembershipLevel.PREMIUM
    "VIP" -> MembershipLevel.VIP
    else -> MembershipLevel.BASIC
}

fun String.toQrAuthStatus(): QrAuthStatus = when (this.uppercase()) {
    "PENDING" -> QrAuthStatus.PENDING
    "SCANNED" -> QrAuthStatus.SCANNED
    "AUTHENTICATED" -> QrAuthStatus.AUTHENTICATED
    "EXPIRED" -> QrAuthStatus.EXPIRED
    "FAILED" -> QrAuthStatus.FAILED
    else -> QrAuthStatus.FAILED
}
