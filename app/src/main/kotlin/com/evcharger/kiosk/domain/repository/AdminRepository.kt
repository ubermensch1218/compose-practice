package com.evcharger.kiosk.domain.repository

import com.evcharger.kiosk.domain.model.ConnectorCommand
import com.evcharger.kiosk.domain.model.LogFilter
import com.evcharger.kiosk.domain.model.SettlementSummary
import com.evcharger.kiosk.domain.model.SystemLog
import java.time.LocalDate

interface AdminRepository {

    suspend fun getLogs(
        filter: LogFilter,
        limit: Int = 50,
        offset: Int = 0
    ): Result<List<SystemLog>>

    suspend fun getSettlement(
        startDate: LocalDate,
        endDate: LocalDate
    ): Result<SettlementSummary>

    suspend fun controlConnector(
        connectorId: String,
        command: ConnectorCommand
    ): Result<Unit>

    suspend fun rebootSystem(): Result<Unit>

    suspend fun emergencyStop(): Result<Unit>
}
