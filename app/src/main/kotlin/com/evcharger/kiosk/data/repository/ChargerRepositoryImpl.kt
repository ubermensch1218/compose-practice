package com.evcharger.kiosk.data.repository

import com.evcharger.kiosk.data.datasource.mock.MockChargerDataSource
import com.evcharger.kiosk.domain.model.Charger
import com.evcharger.kiosk.domain.model.ChargerStatus
import com.evcharger.kiosk.domain.model.Connector
import com.evcharger.kiosk.domain.model.ConnectorStatus
import com.evcharger.kiosk.domain.repository.ChargerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChargerRepositoryImpl @Inject constructor(
    private val dataSource: MockChargerDataSource
) : ChargerRepository {

    override suspend fun getCharger(): Result<Charger> = runCatching {
        dataSource.getCharger()
    }

    override fun observeChargerStatus(): Flow<ChargerStatus> =
        dataSource.observeChargerStatus()

    override suspend fun getConnector(connectorId: String): Result<Connector> = runCatching {
        dataSource.getConnector(connectorId)
            ?: throw NoSuchElementException("Connector not found: $connectorId")
    }

    override fun observeConnectors(): Flow<List<Connector>> =
        dataSource.observeConnectors()

    override fun observeConnectorStatus(connectorId: String): Flow<ConnectorStatus> =
        dataSource.observeConnectorStatus(connectorId)
}
