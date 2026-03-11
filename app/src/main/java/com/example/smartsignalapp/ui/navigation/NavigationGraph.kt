package com.example.smartsignalapp.ui.navigation

import androidx.compose.runtime.Composable

enum class Screen {
    Dashboard,
    History,
    Map,
    Profile
}

@Composable
fun NavigationGraph(
    currentScreen: Screen,
    onNavigateToProfile: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToMap: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    content: @Composable () -> Unit
) {
    content()
}
