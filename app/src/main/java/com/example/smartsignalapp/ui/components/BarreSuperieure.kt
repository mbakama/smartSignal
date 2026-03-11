package com.example.smartsignalapp.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import kotlin.OptIn

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarreSuperieure() {
    TopAppBar(
        title = {
            Text(
                "SmartSignal",
                color = Color(0xFF195DE6),
                fontWeight = FontWeight.Bold
            )
        },
        actions = {
            IconButton(onClick = {}) {
                Icon(Icons.Default.Settings, contentDescription = "Paramètres")
            }
        }
    )
}
