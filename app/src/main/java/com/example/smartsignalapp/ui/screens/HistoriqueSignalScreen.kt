package com.example.smartsignalapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartsignalapp.ui.components.*

@Composable
fun HistoriqueSignalScreen(
    currentScreen: String = "Historique",
    onNavigate: (String) -> Unit = {}
) {
    Scaffold(
        topBar = { HistoriqueTopBar() },
        bottomBar = { BarreNavigation(currentScreen = currentScreen, onNavigate = onNavigate) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            SectionSignalActuel()
            SectionGraphique()
            FiltresHistorique()
            StatistiquesSignal()
            TimelineEvenements()
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}
