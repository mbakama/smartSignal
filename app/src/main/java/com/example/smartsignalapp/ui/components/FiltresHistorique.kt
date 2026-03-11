package com.example.smartsignalapp.ui.components

// Core Compose imports
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun FiltresHistorique() {
    var filtre by remember { mutableStateOf("5m") }

    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .background(Color(0xFFEFF3FF), RoundedCornerShape(12.dp))
            .padding(4.dp)
    ) {
        BoutonFiltre("1 min", "1m", filtre) { filtre = it }
        BoutonFiltre("5 min", "5m", filtre) { filtre = it }
        BoutonFiltre("1 heure", "1h", filtre) { filtre = it }
    }
}

@Composable
fun RowScope.BoutonFiltre(label: String, value: String, selected: String, onSelect: (String) -> Unit) {
    val actif = value == selected

    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(if (actif) Color.White else Color.Transparent)
            .clickable { onSelect(value) }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            fontWeight = FontWeight.Bold,
            color = if (actif) Color(0xFF195DE6) else Color.Gray
        )
    }
}
