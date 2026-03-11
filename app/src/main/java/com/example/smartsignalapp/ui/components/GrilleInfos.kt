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
fun GrilleInfos() {
    Column {
        Row {
            CarteInfo("Opérateur", "Orange")
            CarteInfo("Type réseau", "5G")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row {
            CarteInfo("Puissance", "-85 dBm")
            CarteInfo("Cell ID", "123456")
        }
    }
}

@Composable
fun RowScope.CarteInfo(titre: String, valeur: String) {
    Card(
        modifier = Modifier
            .weight(1f)
            .padding(4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                titre,
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                valeur,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
