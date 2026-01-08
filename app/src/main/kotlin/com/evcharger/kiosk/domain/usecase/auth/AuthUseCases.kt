package com.evcharger.kiosk.domain.usecase.auth

import com.evcharger.kiosk.domain.model.QrAuthSession
import com.evcharger.kiosk.domain.model.QrAuthStatus
import com.evcharger.kiosk.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthenticateByCardUseCase {
    suspend operator fun invoke(cardId: String): Result<User>
}

interface StartQrAuthUseCase {
    suspend operator fun invoke(): Result<QrAuthSession>
}

interface ObserveQrAuthUseCase {
    operator fun invoke(sessionId: String): Flow<QrAuthStatus>
}

interface SendVerificationCodeUseCase {
    suspend operator fun invoke(phoneNumber: String): Result<Unit>
}

interface VerifyCodeUseCase {
    suspend operator fun invoke(
        phoneNumber: String,
        code: String
    ): Result<User>
}

interface AuthenticateAdminUseCase {
    suspend operator fun invoke(password: String): Result<User>
}

interface GetCurrentUserUseCase {
    suspend operator fun invoke(): Result<User?>
}

interface LogoutUseCase {
    suspend operator fun invoke(): Result<Unit>
}
