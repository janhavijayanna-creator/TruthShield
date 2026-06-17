package com.example.truthshield.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.truthshield.repository.DetectionRepository

@Composable
fun HistoryScreen() {

    var detections by remember {
        mutableStateOf(listOf<String>())
    }

    LaunchedEffect(Unit) {

        DetectionRepository()
            .getDetections {

                detections = it
            }
    }

    LazyColumn(
        modifier = Modifier.padding(16.dp)
    ) {

        items(detections) { item ->

            Text(
                text = item,
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}