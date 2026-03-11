package com.example.smartsignalapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SectionControle() {
    var rafraichissementAuto by remember { mutableStateOf(true) }

    Card(shape = RoundedCornerShape(16.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(
                    checked = rafraichissementAuto,
                    onCheckedChange = { rafraichissementAuto = it }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Actualisation auto")
            }
            Button(onClick = {}) {
                Icon(Icons.Default.Refresh, null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Actualiser")
            }
        }
    }
}
