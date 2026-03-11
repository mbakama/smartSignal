package com.example.smartsignalapp.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable

@Composable
fun BarreNavigation(
    currentScreen: String = "Tableau",
    onNavigate: (String) -> Unit = {}
) {
    NavigationBar {
        NavigationBarItem(
            selected = currentScreen == "Tableau",
            onClick = { onNavigate("Tableau") },
            icon = { Icon(Icons.Default.Dashboard, null) },
            label = { Text("Tableau") }
        )

        NavigationBarItem(
            selected = currentScreen == "Historique",
            onClick = { onNavigate("Historique") },
            icon = { Icon(Icons.Default.History, null) },
            label = { Text("Historique") }
        )

        NavigationBarItem(
            selected = currentScreen == "Scanner",
            onClick = { onNavigate("Scanner") },
            icon = { Icon(Icons.Default.NetworkCell, null) },
            label = { Text("Scanner") }
        )

        NavigationBarItem(
            selected = currentScreen == "Carte",
            onClick = { onNavigate("Carte") },
            icon = { Icon(Icons.Default.Map, null) },
            label = { Text("Carte") }
        )

        NavigationBarItem(
            selected = currentScreen == "Profil",
            onClick = { onNavigate("Profil") },
            icon = { Icon(Icons.Default.Person, null) },
            label = { Text("Profil") }
        )
    }
}
