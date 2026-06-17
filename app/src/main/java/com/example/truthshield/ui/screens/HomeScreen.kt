package com.example.truthshield.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.truthshield.repository.DetectionRepository

@Composable
fun HomeScreen(
    navController: androidx.navigation.NavController
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "TruthShield",
            style = MaterialTheme.typography.headlineLarge
        )

        Text(
            text = "AI Content Authenticity Detector",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(30.dp))

        ElevatedCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text("Detection Status")
                Text("Ready for Analysis")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {

                DetectionRepository()
                    .saveDetection(
                        "AI Generated",
                        87
                    )

                navController.navigate("result")
            }
        ) {
            Text("Analyze Content")
        }
        Button(
            onClick = {
                navController.navigate("detection")
            }
        ) {
            Text("Open Detection")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                navController.navigate("history")
            }
        ) {
            Text("History")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                navController.navigate("settings")
            }
        ) {
            Text("Settings")
        }
    }
}