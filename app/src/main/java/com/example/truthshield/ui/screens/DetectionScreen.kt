package com.example.truthshield.ui.screens


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.rememberCoroutineScope
import android.content.Intent
import android.os.Build
import androidx.compose.ui.platform.LocalContext
import com.example.truthshield.service.ForegroundCaptureService
import androidx.compose.runtime.LaunchedEffect
import com.example.truthshield.service.GeminiResultHolder
import kotlinx.coroutines.delay
@Composable
fun DetectionScreen(
    navController: androidx.navigation.NavController
) {
    var result by remember {
        mutableStateOf("No analysis yet")
    }
    val context = LocalContext.current
    var saveStatus by remember {
        mutableStateOf("")
    }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {

        while (true) {

            if (GeminiResultHolder.result.isNotBlank()) {

                result = GeminiResultHolder.result
            }

            delay(500)
        }
    }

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

                Text(
                    text = "Status",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(result)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = {
                GeminiResultHolder.result = ""
                result = "Analyzing..."

                val intent = Intent(
                    context,
                    ForegroundCaptureService::class.java
                )

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }

            }
        ) {
            Text("Analyze Current Content")
        }
        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                navController.navigate("preview") {
                    launchSingleTop = true
                }
            }
        ) {
            Text("View Screenshot")
        }
        Spacer(modifier = Modifier.height(20.dp))

        Text(text = result)

        Spacer(modifier = Modifier.height(10.dp))

        Text(text = saveStatus)
    }
}

