package com.example.smartsignalapp.ui.components

// Core Compose imports
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StatistiquesSignal() {
    Row(
        modifier = Modifier.padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CarteStat("Moyenne", "-82 dBm")
        CarteStat("Meilleur", "-65 dBm")
        CarteStat("Pire", "-104 dBm")
    }
}

@Composable
fun RowScope.CarteStat(titre: String, valeur: String) {
    Card(
        modifier = Modifier
            .weight(1f)
            .padding(4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                titre.uppercase(),
                fontSize = 11.sp,
                color = Color.Gray
            )
            Text(
                valeur,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
