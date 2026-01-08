package com.evcharger.kiosk.domain.model

data class Connector(
    val id: String,
    val chargerId: String,
    val type: ConnectorType,
    val powerKw: Double,
    val status: ConnectorStatus,
    val currentSession: ChargingSession?
) {
    val isAvailable: Boolean get() = status == ConnectorStatus.AVAILABLE
    val displayPower: String get() = "${powerKw.toInt()}kW"
}

enum class ConnectorType(val displayName: String, val isAc: Boolean) {
    AC_SINGLE_PHASE("AC 단상", true),
    AC_THREE_PHASE("AC 3상", true),
    DC_CHADEMO("DC 차데모", false),
    DC_COMBO("DC 콤보", false),
    DC_GB_T("DC GB/T", false);

    val isDc: Boolean get() = !isAc
}

enum class ConnectorStatus {
    AVAILABLE,
    PREPARING,
    CHARGING,
    SUSPENDED,
    FINISHING,
    RESERVED,
    UNAVAILABLE,
    FAULT;

    val canStartCharging: Boolean get() = this == AVAILABLE
}
