package com.evcharger.kiosk.domain.repository

import com.evcharger.kiosk.domain.model.EncryptedCardData
import com.evcharger.kiosk.domain.model.QrAuthSession
import com.evcharger.kiosk.domain.model.QrAuthStatus
import com.evcharger.kiosk.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {

    suspend fun authenticateByMemberCard(cardId: String): Result<User>

    suspend fun authenticateByCreditCard(cardData: EncryptedCardData): Result<User>

    suspend fun generateQrCode(): Result<QrAuthSession>

    fun observeQrAuthStatus(sessionId: String): Flow<QrAuthStatus>

    suspend fun sendVerificationCode(phoneNumber: String): Result<Unit>

    suspend fun verifyCode(phoneNumber: String, code: String): Result<User>

    suspend fun authenticateAdmin(password: String): Result<User>

    suspend fun logout(): Result<Unit>

    suspend fun getCurrentUser(): Result<User?>
}
