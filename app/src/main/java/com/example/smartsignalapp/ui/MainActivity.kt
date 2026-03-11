package com.example.smartsignalapp.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.smartsignalapp.model.CellSignalModel
import com.example.smartsignalapp.service.SignalQuality
import com.example.smartsignalapp.viewmodel.SignalViewModel
import com.example.smartsignalapp.ui.screens.TableauDeBord
import com.example.smartsignalapp.ui.screens.HistoriqueSignalScreen
import com.example.smartsignalapp.ui.screens.MapScreen
import com.example.smartsignalapp.ui.screens.ProfileScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.MaterialTheme
import com.example.smartsignalapp.ui.navigation.BottomNavigationBar
import kotlinx.coroutines.delay

enum class Screen {
    Dashboard,
    History,
    Map,
    Profile
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SmartSignalApp(this)
        }
    }
}

@Composable
fun SmartSignalApp(context: android.content.Context) {
    val signalViewModel: SignalViewModel = viewModel()
    
    // Collect state from ViewModel
    val signalData by signalViewModel.signalData.collectAsState()
    val signalQuality by signalViewModel.signalQuality.collectAsState()
    val hasPermissions by signalViewModel.hasPermissions.collectAsState()
    val isAutoRefreshEnabled by signalViewModel.isAutoRefreshEnabled.collectAsState()
    val isLoading by signalViewModel.isLoading.collectAsState()
    
    var currentScreen by remember { mutableStateOf(Screen.Dashboard) }

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions: Map<String, Boolean> ->
        val granted = permissions.values.all { it }
        signalViewModel.setPermissionsGranted(granted)
    }

    // Auto-refresh timer
    LaunchedEffect(hasPermissions, isAutoRefreshEnabled) {
        if (hasPermissions && isAutoRefreshEnabled && currentScreen == Screen.Dashboard) {
            signalViewModel.startAutoRefresh()
        }
    }

    // Check permissions on launch
    LaunchedEffect(Unit) {
        val permissions = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.READ_PHONE_STATE
        )
        
        val granted = permissions.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }
        
        if (!granted) {
            permissionLauncher.launch(permissions)
        } else {
            signalViewModel.setPermissionsGranted(true)
        }
    }

    if (hasPermissions) {
        val showBottomBar = currentScreen in listOf(Screen.Dashboard, Screen.History, Screen.Map)
        
        androidx.compose.material3.Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    BottomNavigationBar(
                        currentScreen = when (currentScreen) {
                            Screen.Dashboard -> "Dashboard"
                            Screen.History -> "History"
                            Screen.Map -> "Map"
                            else -> "Dashboard"
                        },
                        onNavigate = { screen ->
                            when (screen) {
                                "Dashboard" -> currentScreen = Screen.Dashboard
                                "History" -> currentScreen = Screen.History
                                "Map" -> currentScreen = Screen.Map
                                "Profile" -> currentScreen = Screen.Profile
                            }
                        }
                    )
                }
            }
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues)) {
                when (currentScreen) {
                    Screen.Dashboard -> TableauDeBord(
                        currentScreen = "Tableau",
                        onNavigate = { screen ->
                            when (screen) {
                                "Historique" -> currentScreen = Screen.History
                                "Profil" -> currentScreen = Screen.Profile
                                "Carte" -> currentScreen = Screen.Map
                            }
                        }
                    )
                    Screen.History -> HistoriqueSignalScreen(
                        currentScreen = "Historique",
                        onNavigate = { screen ->
                            when (screen) {
                                "Tableau" -> currentScreen = Screen.Dashboard
                                "Profil" -> currentScreen = Screen.Profile
                                "Carte" -> currentScreen = Screen.Map
                            }
                        }
                    )
                    Screen.Map -> MapScreen(
                        onNavigateBack = { currentScreen = Screen.Dashboard }
                    )
                    Screen.Profile -> ProfileScreen(
                        onNavigateBack = { currentScreen = Screen.Dashboard }
                    )
                }
            }
        }
    } else {
        // Permission request screen
        androidx.compose.foundation.layout.Column(
            modifier = androidx.compose.ui.Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
        ) {
            androidx.compose.material3.Text(
                text = "SmartSignal",
                fontSize = 32.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.height(32.dp))
            
            androidx.compose.material3.Text(
                text = "Permissions Required",
                fontSize = 20.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
            )
            
            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.height(16.dp))
            
            androidx.compose.material3.Text(
                text = "SmartSignal needs location and phone state permissions to analyze your cellular network signal.",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.ui.Modifier.height(32.dp))
            
            androidx.compose.material3.Button(
                onClick = { 
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                            Manifest.permission.READ_PHONE_STATE
                        )
                    )
                }
            ) {
                androidx.compose.material3.Text("Grant Permissions")
            }
        }
    }
}
