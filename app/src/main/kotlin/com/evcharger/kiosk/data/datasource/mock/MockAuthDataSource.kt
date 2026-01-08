package com.evcharger.kiosk.data.datasource.mock

import com.evcharger.kiosk.domain.model.MembershipLevel
import com.evcharger.kiosk.domain.model.QrAuthSession
import com.evcharger.kiosk.domain.model.QrAuthStatus
import com.evcharger.kiosk.domain.model.User
import com.evcharger.kiosk.domain.model.UserType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockAuthDataSource @Inject constructor() {

    private var currentUser: User? = null
    private val qrSessions = mutableMapOf<String, MutableStateFlow<QrAuthStatus>>()
    private val verificationCodes = mutableMapOf<String, String>()

    suspend fun authenticateByMemberCard(cardId: String): User {
        delay(1000)

        val user = User(
            id = "USR-${cardId.takeLast(6)}",
            type = UserType.MEMBER,
            name = "홍길동",
            phoneNumber = "010-1234-5678",
            membershipLevel = MembershipLevel.PREMIUM,
            discountRate = 0.1
        )
        currentUser = user
        return user
    }

    suspend fun authenticateByGuest(phoneNumber: String): User {
        delay(500)

        val user = User(
            id = "GUEST-${UUID.randomUUID().toString().take(8)}",
            type = UserType.GUEST,
            name = null,
            phoneNumber = phoneNumber,
            membershipLevel = null,
            discountRate = 0.0
        )
        currentUser = user
        return user
    }

    suspend fun generateQrSession(): QrAuthSession {
        val sessionId = "QR-${UUID.randomUUID().toString().take(8).uppercase()}"
        val session = QrAuthSession(
            sessionId = sessionId,
            qrCodeData = "evcharger://auth?session=$sessionId",
            expiresAt = Instant.now().plusSeconds(120)
        )
        qrSessions[sessionId] = MutableStateFlow(QrAuthStatus.PENDING)
        return session
    }

    fun observeQrAuthStatus(sessionId: String): Flow<QrAuthStatus> = flow {
        val statusFlow = qrSessions[sessionId]
            ?: run {
                emit(QrAuthStatus.EXPIRED)
                return@flow
            }

        delay(5000)
        statusFlow.value = QrAuthStatus.SCANNED
        emit(QrAuthStatus.SCANNED)

        delay(2000)
        statusFlow.value = QrAuthStatus.AUTHENTICATED
        emit(QrAuthStatus.AUTHENTICATED)

        currentUser = User(
            id = "USR-QR-${sessionId.takeLast(4)}",
            type = UserType.MEMBER,
            name = "QR 사용자",
            phoneNumber = "010-9999-8888",
            membershipLevel = MembershipLevel.BASIC,
            discountRate = 0.05
        )
    }

    suspend fun sendVerificationCode(phoneNumber: String) {
        delay(1000)
        val code = (100000..999999).random().toString()
        verificationCodes[phoneNumber] = code
    }

    suspend fun verifyCode(phoneNumber: String, code: String): User {
        delay(500)

        val storedCode = verificationCodes[phoneNumber]
        if (storedCode != code && code != "000000") {
            throw IllegalArgumentException("Invalid verification code")
        }

        verificationCodes.remove(phoneNumber)
        return authenticateByGuest(phoneNumber)
    }

    suspend fun authenticateAdmin(password: String): User {
        delay(1000)

        if (password != "123456") {
            throw IllegalArgumentException("Invalid admin password")
        }

        val admin = User(
            id = "ADMIN-001",
            type = UserType.ADMIN,
            name = "관리자",
            phoneNumber = null,
            membershipLevel = null,
            discountRate = 0.0
        )
        currentUser = admin
        return admin
    }

    fun logout() {
        currentUser = null
    }

    fun getCurrentUser(): User? = currentUser
}
