package com.example.truthshield.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.*
import com.example.truthshield.ui.screens.HomeScreen
import com.example.truthshield.ui.screens.HistoryScreen
import com.example.truthshield.ui.screens.SettingsScreen
import com.example.truthshield.ui.screens.ResultScreen
import com.example.truthshield.ui.screens.DetectionScreen
import com.example.truthshield.ui.screens.PreviewScreen
import com.example.truthshield.ui.screens.DetectionDetailScreen

@Composable
fun NavGraph(
    openPreview: Boolean = false
) {

    val navController = rememberNavController()

    val startDestination =
        if (openPreview) "preview" else "home"

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        composable("home") {
            HomeScreen(navController)
        }

        composable("detection") {
            DetectionScreen(navController)
        }

        composable("history") {
            HistoryScreen(navController)
        }

        composable("settings") {
            SettingsScreen()
        }

        composable("result") {
            ResultScreen()
        }

        composable("preview") {
            PreviewScreen(navController)
        }
        composable("detail") {
            DetectionDetailScreen()
        }
    }
}