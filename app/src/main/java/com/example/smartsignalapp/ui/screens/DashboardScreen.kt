package com.example.smartsignalapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartsignalapp.model.CellSignalModel
import com.example.smartsignalapp.service.SignalQuality
import com.example.smartsignalapp.ui.components.SignalHeroSection
import com.example.smartsignalapp.ui.components.NetworkInfoCard
import com.example.smartsignalapp.ui.components.SignalHistoryChart
import com.example.smartsignalapp.ui.components.ControlPanel

@Composable
fun SignalScreen(
    signalData: CellSignalModel,
    signalQuality: SignalQuality,
    onRefresh: () -> Unit,
    onToggleAutoRefresh: () -> Unit,
    isAutoRefreshEnabled: Boolean,
    onNavigateToProfile: () -> Unit = {}
) {
    val signalPercentage = calculateSignalPercentage(signalData.signalDbm)
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        
        // Title with settings icon
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "SmartSignal",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center),
                color = MaterialTheme.colorScheme.onSurface
            )
            IconButton(
                onClick = onNavigateToProfile,
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Icon(Icons.Default.Settings, contentDescription = "Settings")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        SignalHeroSection(
            percentage = signalPercentage,
            signalQuality = signalQuality
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        ControlPanel(
            isAutoRefreshEnabled = isAutoRefreshEnabled,
            onRefresh = onRefresh,
            onToggleAutoRefresh = onToggleAutoRefresh
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NetworkInfoCard(
                icon = Icons.Default.SignalCellularAlt,
                label = "OPERATOR",
                value = signalData.operator,
                modifier = Modifier.weight(1f)
            )
            NetworkInfoCard(
                icon = Icons.Default.NetworkCell,
                label = "NETWORK",
                value = signalData.networkType,
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NetworkInfoCard(
                icon = Icons.Default.NetworkWifi,
                label = "STRENGTH",
                value = "${signalData.signalDbm} dBm",
                modifier = Modifier.weight(1f)
            )
            NetworkInfoCard(
                icon = Icons.Default.LocationOn,
                label = "CELL ID",
                value = if (signalData.cellId != -1) signalData.cellId.toString() else "N/A",
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        SignalHistoryChart()
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}

fun calculateSignalPercentage(signalDbm: Int): Int {
    return when {
        signalDbm >= -50 -> 100
        signalDbm >= -60 -> 80
        signalDbm >= -70 -> 60
        signalDbm >= -80 -> 40
        signalDbm >= -90 -> 20
        signalDbm >= -100 -> 10
        else -> 5
    }
}
