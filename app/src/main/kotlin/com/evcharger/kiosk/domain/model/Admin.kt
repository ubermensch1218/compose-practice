package com.evcharger.kiosk.domain.model

import java.time.Duration
import java.time.Instant
import java.time.LocalDate

data class SystemLog(
    val id: String,
    val timestamp: Instant,
    val level: LogLevel,
    val category: LogCategory,
    val message: String,
    val metadata: Map<String, String>?
)

enum class LogLevel { DEBUG, INFO, WARN, ERROR }

enum class LogCategory { CHARGING, AUTH, PAYMENT, SYSTEM, HARDWARE }

data class LogFilter(
    val level: LogLevel?,
    val category: LogCategory?,
    val startTime: Instant?,
    val endTime: Instant?
)

data class SettlementSummary(
    val period: ClosedRange<LocalDate>,
    val totalSessions: Int,
    val totalEnergy: Double,
    val totalRevenue: Money,
    val averageEnergyPerSession: Double,
    val connectorBreakdown: List<ConnectorSettlement>,
    val dailyBreakdown: List<DailySettlement>
)

data class ConnectorSettlement(
    val connectorId: String,
    val connectorType: ConnectorType,
    val sessionCount: Int,
    val energy: Double,
    val revenue: Money
)

data class DailySettlement(
    val date: LocalDate,
    val sessionCount: Int,
    val energy: Double,
    val revenue: Money
)

enum class ConnectorCommand {
    ENABLE,
    DISABLE,
    RESET,
    UNLOCK
}

data class DisplaySettings(
    val brightness: Int,
    val screenSaverTimeout: Duration
)

data class AudioSettings(
    val volume: Int,
    val voiceGuidanceEnabled: Boolean
)

data class NetworkStatus(
    val isConnected: Boolean,
    val ipAddress: String?,
    val serverUrl: String,
    val lastSyncTime: Instant?
)
