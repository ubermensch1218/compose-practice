package com.evcharger.kiosk.presentation.navigation

import kotlinx.serialization.Serializable

sealed interface Route {

    @Serializable
    data object Idle : Route

    @Serializable
    data object AuthSelect : Route

    @Serializable
    data class AuthCard(val type: String) : Route

    @Serializable
    data object AuthQr : Route

    @Serializable
    data object AuthGuest : Route

    @Serializable
    data object ConnectorSelect : Route

    @Serializable
    data object ChargeOption : Route

    @Serializable
    data object PaymentConfirm : Route

    @Serializable
    data class ChargeGuide(val connectorId: String) : Route

    @Serializable
    data class Charging(val sessionId: String) : Route

    @Serializable
    data class ChargeComplete(val sessionId: String) : Route

    @Serializable
    data object History : Route

    @Serializable
    data object Pricing : Route

    @Serializable
    data object Support : Route

    @Serializable
    data object AdminLogin : Route

    @Serializable
    data object AdminDashboard : Route

    @Serializable
    data object AdminControl : Route

    @Serializable
    data object AdminLogs : Route

    @Serializable
    data object AdminSettings : Route

    @Serializable
    data object AdminSettlement : Route
}
