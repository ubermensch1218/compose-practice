package com.evcharger.kiosk.data.repository

import com.evcharger.kiosk.data.datasource.mock.MockAuthDataSource
import com.evcharger.kiosk.domain.model.EncryptedCardData
import com.evcharger.kiosk.domain.model.QrAuthSession
import com.evcharger.kiosk.domain.model.QrAuthStatus
import com.evcharger.kiosk.domain.model.User
import com.evcharger.kiosk.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val dataSource: MockAuthDataSource
) : AuthRepository {

    override suspend fun authenticateByMemberCard(cardId: String): Result<User> = runCatching {
        dataSource.authenticateByMemberCard(cardId)
    }

    override suspend fun authenticateByCreditCard(cardData: EncryptedCardData): Result<User> =
        runCatching {
            dataSource.authenticateByMemberCard("CREDIT-${cardData.encryptedPan.takeLast(4)}")
        }

    override suspend fun generateQrCode(): Result<QrAuthSession> = runCatching {
        dataSource.generateQrSession()
    }

    override fun observeQrAuthStatus(sessionId: String): Flow<QrAuthStatus> =
        dataSource.observeQrAuthStatus(sessionId)

    override suspend fun sendVerificationCode(phoneNumber: String): Result<Unit> = runCatching {
        dataSource.sendVerificationCode(phoneNumber)
    }

    override suspend fun verifyCode(phoneNumber: String, code: String): Result<User> = runCatching {
        dataSource.verifyCode(phoneNumber, code)
    }

    override suspend fun authenticateAdmin(password: String): Result<User> = runCatching {
        dataSource.authenticateAdmin(password)
    }

    override suspend fun logout(): Result<Unit> = runCatching {
        dataSource.logout()
    }

    override suspend fun getCurrentUser(): Result<User?> = runCatching {
        dataSource.getCurrentUser()
    }
}
