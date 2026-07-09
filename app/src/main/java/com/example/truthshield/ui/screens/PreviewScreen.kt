package com.example.truthshield.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.example.truthshield.service.ScreenshotData
import com.example.truthshield.service.GeminiResultHolder
import java.io.File

@Composable
fun PreviewScreen(
    navController: androidx.navigation.NavController
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Screenshot Preview",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (ScreenshotData.imageCaptured) {

            val file = File(ScreenshotData.screenshotPath)

            if (file.exists()) {

                val bitmap =
                    BitmapFactory.decodeFile(file.absolutePath)

                bitmap?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "Captured Screenshot",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                    )
                }

            } else {

                Text(
                    text = ScreenshotData.screenshotPath
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Gemini Analysis",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                text = GeminiResultHolder.result,
                modifier = Modifier.padding(16.dp)
            )

        }
    }
}