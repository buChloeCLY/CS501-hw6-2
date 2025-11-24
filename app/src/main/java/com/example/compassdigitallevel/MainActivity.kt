package com.example.compassdigitallevel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        setContent {
            CompassDigitalLevelTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(viewModel = viewModel)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.startSensors()
    }

    override fun onPause() {
        super.onPause()
        viewModel.stopSensors()
    }
}

@Composable
fun MainScreen(viewModel: MainViewModel) {
    var uiState by remember { mutableStateOf(CompassUiState()) }
    LaunchedEffect(key1 = viewModel) {
        viewModel.onUiStateUpdate = { newState ->
            uiState = newState
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0f3460),
                        Color(0xFF1a1a2e),
                        Color(0xFF16213e)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // App title
            Text(
                text = "Compass & Digital Level",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            )

            // Compass
            Text(
                text = "Compass",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Compass(
                heading = uiState.heading,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            // Heading value
            Text(
                text = "Heading: %.1f° %s".format(
                    uiState.heading,
                    getDirectionFromHeading(uiState.heading)
                ),
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .align(Alignment.CenterHorizontally)
            )

            // Digital Level
            Text(
                text = "Digital Level",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )

            DigitalLevel(
                roll = uiState.roll,
                pitch = uiState.pitch,
                isLevel = uiState.isLevel,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )
        }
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

@Composable
fun CompassDigitalLevelTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        content = content
    )
}