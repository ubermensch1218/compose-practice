package com.evcharger.kiosk.domain.model

import java.time.Duration

sealed interface ChargeOption {
    data object FullCharge : ChargeOption

    data class ByAmount(val amount: Money) : ChargeOption

    data class ByDuration(val duration: Duration) : ChargeOption

    data class ByEnergy(val energyKwh: Double) : ChargeOption
}
