package com.example.compassdigitallevel

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

// Compass displays a rotating needle and direction markers

@Composable
fun Compass(
    heading: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(Color(0xFF1a1a2e), shape = MaterialTheme.shapes.extraLarge)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Compass background with markers
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val center = center
            val radius = size.minDimension / 2
            val innerRadius = radius * 0.8f

            // Draw compass circle
            drawCircle(
                color = Color(0xFF16213e),
                radius = radius,
                center = center
            )

            // Draw inner circle
            drawCircle(
                color = Color(0xFF0f3460),
                radius = innerRadius,
                center = center
            )

            // Draw direction markers (N, E, S, W)
            val directions = listOf("N", "E", "S", "W")
            for (i in 0 until 360 step 30) {
                val angle = Math.toRadians(i.toDouble()).toFloat()
                val isCardinal = i % 90 == 0
                val markerLength = if (isCardinal) radius * 0.15f else radius * 0.08f
                val textDistance = radius * 0.7f

                val start = Offset(
                    x = center.x + innerRadius * cos(angle),
                    y = center.y + innerRadius * sin(angle)
                )
                val end = Offset(
                    x = center.x + (innerRadius - markerLength) * cos(angle),
                    y = center.y + (innerRadius - markerLength) * sin(angle)
                )

                // Draw marker line
                drawLine(
                    color = Color.White,
                    start = start,
                    end = end,
                    strokeWidth = if (isCardinal) 3f else 1f
                )

                // Draw direction text for cardinal points
                if (isCardinal) {
                    val direction = directions[i / 90]
                    val textX = center.x + textDistance * cos(angle) - 10
                    val textY = center.y + textDistance * sin(angle) + 5
                }
            }

            // Draw compass needle with rotation
            rotate(degrees = -heading) {
                // North needle (red)
                drawLine(
                    color = Color.Red,
                    start = center,
                    end = Offset(center.x, center.y - innerRadius * 0.9f),
                    strokeWidth = 4f
                )

                // South needle (white)
                drawLine(
                    color = Color.White,
                    start = center,
                    end = Offset(center.x, center.y + innerRadius * 0.9f),
                    strokeWidth = 4f
                )

                // Center circle
                drawCircle(
                    color = Color(0xFFe94560),
                    radius = 10f,
                    center = center
                )
            }
        }

        // Direction text overlay
        Text(
            text = getDirectionFromHeading(heading),
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// Convert heading angle to compass direction
private fun getDirectionFromHeading(heading: Float): String {
    return when {
        heading >= 337.5 || heading < 22.5 -> "N"
        heading >= 22.5 && heading < 67.5 -> "NE"
        heading >= 67.5 && heading < 112.5 -> "E"
        heading >= 112.5 && heading < 157.5 -> "SE"
        heading >= 157.5 && heading < 202.5 -> "S"
        heading >= 202.5 && heading < 247.5 -> "SW"
        heading >= 247.5 && heading < 292.5 -> "W"
        heading >= 292.5 && heading < 337.5 -> "NW"
        else -> "N"
    }
}