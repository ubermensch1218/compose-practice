package com.evcharger.kiosk.presentation.common.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.evcharger.kiosk.domain.model.ChargerStatus
import com.evcharger.kiosk.domain.model.ConnectorStatus
import com.evcharger.kiosk.presentation.common.theme.ChargingGreen
import com.evcharger.kiosk.presentation.common.theme.Error
import com.evcharger.kiosk.presentation.common.theme.Warning

@Composable
fun StatusIndicator(
    status: ChargerStatus,
    modifier: Modifier = Modifier
) {
    val (color, label) = when (status) {
        ChargerStatus.AVAILABLE -> ChargingGreen to "사용 가능"
        ChargerStatus.IN_USE -> Warning to "사용 중"
        ChargerStatus.MAINTENANCE -> Warning to "점검 중"
        ChargerStatus.OFFLINE -> Error to "오프라인"
        ChargerStatus.FAULT -> Error to "고장"
    }

    StatusIndicatorContent(color = color, label = label, modifier = modifier)
}

@Composable
fun ConnectorStatusIndicator(
    status: ConnectorStatus,
    modifier: Modifier = Modifier
) {
    val (color, label) = when (status) {
        ConnectorStatus.AVAILABLE -> ChargingGreen to "사용 가능"
        ConnectorStatus.PREPARING -> Warning to "준비 중"
        ConnectorStatus.CHARGING -> ChargingGreen to "충전 중"
        ConnectorStatus.SUSPENDED -> Warning to "일시 중지"
        ConnectorStatus.FINISHING -> Warning to "종료 중"
        ConnectorStatus.RESERVED -> Warning to "예약됨"
        ConnectorStatus.UNAVAILABLE -> Error to "사용 불가"
        ConnectorStatus.FAULT -> Error to "고장"
    }

    StatusIndicatorContent(color = color, label = label, modifier = modifier)
}

@Composable
private fun StatusIndicatorContent(
    color: Color,
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color, CircleShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
