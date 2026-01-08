package com.evcharger.kiosk.domain.repository

import com.evcharger.kiosk.domain.model.Charger
import com.evcharger.kiosk.domain.model.ChargerStatus
import com.evcharger.kiosk.domain.model.Connector
import com.evcharger.kiosk.domain.model.ConnectorStatus
import kotlinx.coroutines.flow.Flow

interface ChargerRepository {

    suspend fun getCharger(): Result<Charger>

    fun observeChargerStatus(): Flow<ChargerStatus>

    suspend fun getConnector(connectorId: String): Result<Connector>

    fun observeConnectors(): Flow<List<Connector>>

    fun observeConnectorStatus(connectorId: String): Flow<ConnectorStatus>
}
