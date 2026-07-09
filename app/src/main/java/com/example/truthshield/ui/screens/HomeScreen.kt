package com.example.truthshield.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.truthshield.repository.DetectionRepository
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.truthshield.data.Detection
import com.example.truthshield.ui.model.DashboardStats
import com.example.truthshield.ui.components.DashboardItem
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun HomeScreen(
    navController: androidx.navigation.NavController
) {
    var stats by remember {
        mutableStateOf(DashboardStats())
    }

    LaunchedEffect(Unit) {

        DetectionRepository().getDashboardStats {
            stats = it
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "🛡️ TruthShield",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Detect AI-generated content from YouTube Shorts and Instagram Reels",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Dashboard",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            DashboardItem(
                title = "Total",
                value = stats.total.toString()
            )

            DashboardItem(
                title = "AI",
                value = stats.ai.toString()
            )

        }
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            DashboardItem(
                title = "Human",
                value = stats.human.toString()
            )

            DashboardItem(
                title = "Confidence",
                value = "${stats.averageConfidence}%"
            )

        }
        Spacer(modifier = Modifier.height(20.dp))

        HorizontalDivider()

        Spacer(modifier = Modifier.height(20.dp))

        Spacer(modifier = Modifier.height(20.dp))
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                navController.navigate("detection")
            }
        ) {
            Text("Open Detection")
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider()

        Spacer(modifier = Modifier.height(20.dp))
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                navController.navigate("history")
            }
        ) {
            Text("History")
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider()

        Spacer(modifier = Modifier.height(20.dp))
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                navController.navigate("settings")
            }
        ) {
            Text("Settings")
        }
    }
}