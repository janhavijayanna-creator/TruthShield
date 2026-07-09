package com.example.truthshield.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.navigation.NavController
import com.example.truthshield.data.Detection
import com.example.truthshield.repository.DetectionRepository
import com.example.truthshield.service.SelectedDetectionHolder

@Composable
fun HistoryScreen(
    navController: NavController
) {

    var detections by remember {
        mutableStateOf<List<Detection>>(emptyList())
    }

    LaunchedEffect(Unit) {
        DetectionRepository().getDetections {
            detections = it
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                DetectionRepository().clearHistory {
                    detections = emptyList()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Clear History")
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {

            items(detections) { detection ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    onClick = {

                        SelectedDetectionHolder.detection = detection

                        navController.navigate("detail")
                    }
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            text = if (detection.verdict.contains("AI", true))
                                "🔴 ${detection.verdict}"
                            else
                                "🟢 ${detection.verdict}",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text("Confidence: ${detection.confidence}%")

                        Text("Platform: ${detection.appName}")

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = detection.reason,
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}