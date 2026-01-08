package com.evcharger.kiosk.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.evcharger.kiosk.presentation.user.charging.ChargingScreen
import com.evcharger.kiosk.presentation.user.idle.IdleScreen

@Composable
fun KioskNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: Route = Route.Idle
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable<Route.Idle> {
            IdleScreen(
                onStartCharging = { navController.navigate(Route.AuthSelect) },
                onPricing = { navController.navigate(Route.Pricing) },
                onHistory = { navController.navigate(Route.AuthSelect) },
                onSupport = { navController.navigate(Route.Support) },
                onAdminAccess = { navController.navigate(Route.AdminLogin) }
            )
        }

        composable<Route.AuthSelect> {
            PlaceholderScreen("인증 방식 선택")
        }

        composable<Route.AuthCard> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.AuthCard>()
            PlaceholderScreen("카드 인증 (${route.type})")
        }

        composable<Route.AuthQr> {
            PlaceholderScreen("QR 인증")
        }

        composable<Route.AuthGuest> {
            PlaceholderScreen("비회원 인증")
        }

        composable<Route.ConnectorSelect> {
            PlaceholderScreen("커넥터 선택")
        }

        composable<Route.ChargeOption> {
            PlaceholderScreen("충전 옵션")
        }

        composable<Route.PaymentConfirm> {
            PlaceholderScreen("결제 확인")
        }

        composable<Route.ChargeGuide> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.ChargeGuide>()
            PlaceholderScreen("충전 안내 (${route.connectorId})")
        }

        composable<Route.Charging> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.Charging>()
            ChargingScreen(
                sessionId = route.sessionId,
                onComplete = { navController.navigate(Route.ChargeComplete(route.sessionId)) }
            )
        }

        composable<Route.ChargeComplete> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.ChargeComplete>()
            PlaceholderScreen("충전 완료 (${route.sessionId})")
        }

        composable<Route.History> {
            PlaceholderScreen("충전 이력")
        }

        composable<Route.Pricing> {
            PlaceholderScreen("요금 안내")
        }

        composable<Route.Support> {
            PlaceholderScreen("고객센터")
        }

        composable<Route.AdminLogin> {
            PlaceholderScreen("관리자 로그인")
        }

        composable<Route.AdminDashboard> {
            PlaceholderScreen("관리자 대시보드")
        }

        composable<Route.AdminControl> {
            PlaceholderScreen("충전기 제어")
        }

        composable<Route.AdminLogs> {
            PlaceholderScreen("로그 조회")
        }

        composable<Route.AdminSettings> {
            PlaceholderScreen("설정")
        }

        composable<Route.AdminSettlement> {
            PlaceholderScreen("정산 조회")
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        androidx.compose.material3.Text(
            text = title,
            style = androidx.compose.material3.MaterialTheme.typography.headlineLarge
        )
    }
}

private val Modifier.Companion.fillMaxSize: Modifier
    get() = androidx.compose.foundation.layout.fillMaxSize()
