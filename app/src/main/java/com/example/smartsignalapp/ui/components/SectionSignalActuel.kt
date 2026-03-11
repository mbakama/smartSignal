package com.example.smartsignalapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SectionSignalActuel() {
    Column(
        modifier = Modifier.padding(16.dp)
    ) {
        Text(
            "Puissance actuelle du signal",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Row(
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                "-78 dBm",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF195DE6)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.TrendingUp,
                    null,
                    tint = Color(0xFF22C55E)
                )

                Text(
                    "+2%",
                    color = Color(0xFF22C55E)
                )
            }
        }

        Text(
            "Mise à jour en temps réel depuis l'antenne la plus proche",
            fontSize = 12.sp,
            color = Color.Gray
        )
    }
}
