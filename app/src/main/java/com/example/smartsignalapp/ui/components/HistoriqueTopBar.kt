package com.example.smartsignalapp.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import kotlin.OptIn

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoriqueTopBar() {
    TopAppBar(
        navigationIcon = {
            IconButton(onClick = {}) {
                Icon(Icons.Default.ArrowBack, null)
            }
        },
        title = {
            Text(
                "Historique du signal",
                fontWeight = FontWeight.Bold
            )
        },
        actions = {
            IconButton(onClick = {}) {
                Icon(Icons.Default.Refresh, null)
            }
        }
    )
}
