package com.example.smartsignalapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NetworkCell
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TimelineEvenements() {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Événements du signal",
            fontWeight = FontWeight.Bold
        )

        EvenementSignal(
            "Signal restauré",
            "Reconnecté à la cellule LTE 49201. Puissance -72 dBm",
            "12:48"
        )

        EvenementSignal(
            "Changement d'antenne",
            "Passage du secteur nord au secteur est",
            "12:35"
        )

        EvenementSignal(
            "Perte de signal",
            "Signal inférieur à -105 dBm pendant 14 secondes",
            "12:22"
        )
    }
}

@Composable
fun EvenementSignal(titre: String, description: String, heure: String) {
    Row {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(Color(0xFFE8EDFF), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.NetworkCell, null, tint = Color(0xFF195DE6))
            }

            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(40.dp)
                    .background(Color.LightGray)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(titre, fontWeight = FontWeight.Bold)
                Text(heure, fontSize = 12.sp, color = Color.Gray)
            }
            Text(description, fontSize = 12.sp, color = Color.Gray)
        }
    }
}
