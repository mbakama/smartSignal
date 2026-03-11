package com.example.smartsignalapp.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun IndicateurSignal() {
    val pourcentageSignal = 0.85f

    val progression by animateFloatAsState(
        targetValue = pourcentageSignal,
        animationSpec = tween(1500)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {

        Canvas(
            modifier = Modifier.size(220.dp)
        ) {

            drawArc(
                color = Color.LightGray,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(12f)
            )

            drawArc(
                color = Color(0xFF195DE6),
                startAngle = -90f,
                sweepAngle = 360 * progression,
                useCenter = false,
                style = Stroke(12f, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            Icon(
                Icons.Default.SignalCellularAlt,
                contentDescription = null,
                tint = Color(0xFF195DE6),
                modifier = Modifier.size(36.dp)
            )

            Text(
                "85%",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "SIGNAL EXCELLENT",
                fontSize = 12.sp,
                color = Color(0xFF195DE6)
            )

            Text(
                "Connexion optimale active",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}
