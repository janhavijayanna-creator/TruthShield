package com.example.truthshield.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.truthshield.service.ScreenshotManager

@Composable
fun DetectionScreen() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "TruthShield Detector",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(30.dp))

        ElevatedCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text("Status")
                Text("Ready for Analysis")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {

                ScreenshotManager.captureScreen()

            }
        ) {
            Text("Analyze Current Content")
        }
    }
}