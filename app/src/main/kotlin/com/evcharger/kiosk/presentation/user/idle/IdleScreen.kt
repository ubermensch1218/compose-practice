package com.evcharger.kiosk.presentation.user.idle

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evcharger.kiosk.domain.model.ChargerStatus
import com.evcharger.kiosk.presentation.common.component.KioskPrimaryButton
import com.evcharger.kiosk.presentation.common.component.KioskTextButton
import com.evcharger.kiosk.presentation.common.component.StatusIndicator
import com.evcharger.kiosk.presentation.common.theme.ChargingGreen
import java.time.format.DateTimeFormatter

@Composable
fun IdleScreen(
    onStartCharging: () -> Unit,
    onPricing: () -> Unit,
    onHistory: () -> Unit,
    onSupport: () -> Unit,
    onAdminAccess: () -> Unit,
    viewModel: IdleViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        is IdleUiState.Loading -> LoadingContent()
        is IdleUiState.Ready -> ReadyContent(
            state = state,
            onStartCharging = onStartCharging,
            onPricing = onPricing,
            onHistory = onHistory,
            onSupport = onSupport,
            onAdminAccess = onAdminAccess
        )
        is IdleUiState.Unavailable -> UnavailableContent(
            reason = state.reason,
            chargerId = state.chargerId
        )
    }
}

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(64.dp),
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun ReadyContent(
    state: IdleUiState.Ready,
    onStartCharging: () -> Unit,
    onPricing: () -> Unit,
    onHistory: () -> Unit,
    onSupport: () -> Unit,
    onAdminAccess: () -> Unit
) {
    var tapCount by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {
                    tapCount++
                    if (tapCount >= 5) {
                        tapCount = 0
                        onAdminAccess()
                    }
                },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusIndicator(status = state.chargerStatus)
            Text(
                text = state.currentTime.format(DateTimeFormatter.ofPattern("HH:mm")),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "EV 충전 서비스",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    state.connectors.forEach { connector ->
                        ConnectorCard(
                            type = connector.type.displayName,
                            power = connector.displayPower,
                            isAvailable = connector.isAvailable
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        if (state.chargerStatus == ChargerStatus.AVAILABLE) {
            KioskPrimaryButton(
                text = "충전 시작하기",
                onClick = onStartCharging,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
            )
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "현재 모든 커넥터가 사용 중입니다",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            KioskTextButton(text = "요금안내", onClick = onPricing)
            KioskTextButton(text = "충전이력", onClick = onHistory)
            KioskTextButton(text = "고객센터", onClick = onSupport)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "충전기 ID: ${state.chargerId}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ConnectorCard(
    type: String,
    power: String,
    isAvailable: Boolean
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isAvailable) ChargingGreen.copy(alpha = 0.1f)
            else MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.ElectricBolt,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = if (isAvailable) ChargingGreen else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = type,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = power,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isAvailable) "사용 가능" else "사용 중",
                style = MaterialTheme.typography.labelMedium,
                color = if (isAvailable) ChargingGreen else MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun UnavailableContent(
    reason: String,
    chargerId: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "서비스 이용 불가",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = reason,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(48.dp))
            Text(
                text = "충전기 ID: $chargerId",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
