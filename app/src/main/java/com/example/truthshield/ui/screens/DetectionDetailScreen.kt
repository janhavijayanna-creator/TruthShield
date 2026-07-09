package com.example.truthshield.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.example.truthshield.service.ScreenshotData
import java.io.File
import com.example.truthshield.service.SelectedDetectionHolder
@Composable
fun DetectionDetailScreen() {

    val detection = SelectedDetectionHolder.detection ?: return

    val file = File(detection.screenshotPath)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {

        Text(
            text = "Detection Details",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (file.exists()) {

            val bitmap =
                BitmapFactory.decodeFile(file.absolutePath)

            bitmap?.let {

                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    text = "Detection Details",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("Verdict: ${detection.verdict}")

                Text("Confidence: ${detection.confidence}%")

                Text("Platform: ${detection.appName}")

                Spacer(modifier = Modifier.height(8.dp))

                Text("Reason:")

                Text(detection.reason)

            }

        }

    }
}