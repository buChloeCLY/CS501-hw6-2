package com.example.compassdigitallevel

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

// Digital level displays roll and pitch values
@Composable
fun DigitalLevel(
    roll: Float,
    pitch: Float,
    isLevel: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(Color(0xFF1a1a2e), shape = MaterialTheme.shapes.extraLarge)
            .padding(16.dp)
    ) {
        // Title
        Text(
            text = "Digital Level",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        // Level status
        Text(
            text = if (isLevel) "Level" else "Not Level",
            color = if (isLevel) Color.Green else Color(0xFFe94560),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = 8.dp)
        )

        // Roll and Pitch indicators
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            // Roll indicator
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ROLL",
                    color = Color.White,
                    fontSize = 14.sp
                )
                RollIndicator(roll = roll)
                Text(
                    text = "%.1f°".format(roll),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Pitch indicator
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "PITCH",
                    color = Color.White,
                    fontSize = 14.sp
                )
                PitchIndicator(pitch = pitch)
                Text(
                    text = "%.1f°".format(pitch),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Combined level indicator
        Text(
            text = "Combined Level",
            color = Color.White,
            fontSize = 14.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        CombinedLevelIndicator(roll = roll, pitch = pitch)
    }
}

/**
 * Visual indicator for roll angle
 */
@Composable
private fun RollIndicator(roll: Float) {
    Box(
        modifier = Modifier
            .size(120.dp, 60.dp)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerX = size.width / 2
            val centerY = size.height / 2
            val bubbleRadius = 8f

            // Draw background
            drawRect(
                color = Color(0xFF16213e),
                size = size
            )

            // Draw center line
            drawLine(
                color = Color.White,
                start = Offset(0f, centerY),
                end = Offset(size.width, centerY),
                strokeWidth = 2f
            )

            // Calculate bubble position based on roll (-45 to 45 degrees range)
            val maxRoll = 45f
            val normalizedRoll = roll.coerceIn(-maxRoll, maxRoll) / maxRoll
            val bubbleX = centerX + (normalizedRoll * (size.width / 2 - bubbleRadius))

            // Draw bubble
            drawCircle(
                color = if (abs(roll) < 2) Color.Green else Color(0xFFe94560),
                radius = bubbleRadius,
                center = Offset(bubbleX, centerY)
            )

            // Draw degree markers
            for (i in -1..1) {
                val markerX = centerX + (i * 0.5f) * size.width / 2
                drawLine(
                    color = Color.White.copy(alpha = 0.5f),
                    start = Offset(markerX, centerY - 10f),
                    end = Offset(markerX, centerY + 10f),
                    strokeWidth = 1f
                )
            }
        }
    }
}

// Visual indicator for pitch angle

@Composable
private fun PitchIndicator(pitch: Float) {
    Box(
        modifier = Modifier
            .size(120.dp, 60.dp)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerX = size.width / 2
            val centerY = size.height / 2
            val bubbleRadius = 8f

            // Draw background
            drawRect(
                color = Color(0xFF16213e),
                size = size
            )

            // Draw center line
            drawLine(
                color = Color.White,
                start = Offset(centerX, 0f),
                end = Offset(centerX, size.height),
                strokeWidth = 2f
            )

            // Calculate bubble position based on pitch (-45 to 45 degrees range)
            val maxPitch = 45f
            val normalizedPitch = pitch.coerceIn(-maxPitch, maxPitch) / maxPitch
            val bubbleY = centerY - (normalizedPitch * (size.height / 2 - bubbleRadius))

            // Draw bubble
            drawCircle(
                color = if (abs(pitch) < 2) Color.Green else Color(0xFFe94560),
                radius = bubbleRadius,
                center = Offset(centerX, bubbleY)
            )

            // Draw degree markers
            for (i in -1..1) {
                val markerY = centerY - (i * 0.5f) * size.height / 2
                drawLine(
                    color = Color.White.copy(alpha = 0.5f),
                    start = Offset(centerX - 10f, markerY),
                    end = Offset(centerX + 10f, markerY),
                    strokeWidth = 1f
                )
            }
        }
    }
}

// Combined level indicator showing both roll and pitch
@Composable
private fun CombinedLevelIndicator(roll: Float, pitch: Float) {
    Box(
        modifier = Modifier
            .size(150.dp)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = center
            val radius = size.minDimension / 3
            val bubbleRadius = 6f

            // Draw target circles
            drawCircle(
                color = Color(0xFF16213e),
                radius = radius,
                center = center
            )

            // Draw crosshair
            drawLine(
                color = Color.White.copy(alpha = 0.3f),
                start = Offset(center.x - radius, center.y),
                end = Offset(center.x + radius, center.y),
                strokeWidth = 1f
            )
            drawLine(
                color = Color.White.copy(alpha = 0.3f),
                start = Offset(center.x, center.y - radius),
                end = Offset(center.x, center.y + radius),
                strokeWidth = 1f
            )

            // Calculate bubble position
            val maxAngle = 10f
            val normalizedRoll = (roll.coerceIn(-maxAngle, maxAngle) / maxAngle) * radius
            val normalizedPitch = (pitch.coerceIn(-maxAngle, maxAngle) / maxAngle) * radius

            val bubbleX = center.x + normalizedRoll
            val bubbleY = center.y - normalizedPitch

            // Draw bubble
            drawCircle(
                color = if (abs(roll) < 2 && abs(pitch) < 2) Color.Green else Color(0xFFe94560),
                radius = bubbleRadius,
                center = Offset(bubbleX, bubbleY)
            )
        }
    }
}