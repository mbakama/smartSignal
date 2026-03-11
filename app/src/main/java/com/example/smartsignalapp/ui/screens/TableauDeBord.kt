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
fun TableauDeBord(
    currentScreen: String = "Tableau",
    onNavigate: (String) -> Unit = {}
) {
    Scaffold(
        topBar = { BarreSuperieure() },
        bottomBar = { BarreNavigation(currentScreen = currentScreen, onNavigate = onNavigate) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            IndicateurSignal()
            SectionControle()
            GrilleInfos()
            GraphiqueSignal()
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}
