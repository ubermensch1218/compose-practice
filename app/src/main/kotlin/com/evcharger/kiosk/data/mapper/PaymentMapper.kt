package com.evcharger.kiosk.data.mapper

import com.evcharger.kiosk.data.dto.PaymentAuthDto
import com.evcharger.kiosk.data.dto.PaymentEstimateDto
import com.evcharger.kiosk.data.dto.PaymentResultDto
import com.evcharger.kiosk.data.dto.ReceiptDto
import com.evcharger.kiosk.domain.model.Money
import com.evcharger.kiosk.domain.model.PaymentAuthorization
import com.evcharger.kiosk.domain.model.PaymentEstimate
import com.evcharger.kiosk.domain.model.PaymentResult
import com.evcharger.kiosk.domain.model.Receipt
import java.time.Duration
import java.time.Instant

fun PaymentEstimateDto.toEntity(): PaymentEstimate = PaymentEstimate(
    chargeAmount = Money.of(chargeAmount),
    discount = Money.of(discount),
    totalAmount = Money.of(totalAmount),
    estimatedEnergy = estimatedEnergy,
    estimatedDuration = Duration.ofSeconds(estimatedDurationSec)
)

fun PaymentAuthDto.toEntity(): PaymentAuthorization = PaymentAuthorization(
    id = authId,
    amount = Money.of(amount),
    expiresAt = Instant.parse(expiresAt)
)

fun PaymentResultDto.toEntity(): PaymentResult = PaymentResult(
    transactionId = transactionId,
    amount = Money.of(amount),
    paymentMethod = paymentMethod,
    timestamp = Instant.parse(timestamp)
)

fun ReceiptDto.toEntity(): Receipt = Receipt(
    id = receiptId,
    sessionId = sessionId,
    content = content,
    issuedAt = Instant.parse(issuedAt)
)
