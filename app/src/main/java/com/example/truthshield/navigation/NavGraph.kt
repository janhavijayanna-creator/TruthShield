package com.example.truthshield.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.*
import com.example.truthshield.ui.screens.HomeScreen
import com.example.truthshield.ui.screens.HistoryScreen
import com.example.truthshield.ui.screens.SettingsScreen
import com.example.truthshield.ui.screens.ResultScreen
import com.example.truthshield.ui.screens.DetectionScreen
@Composable
fun NavGraph() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {

        composable("home") {
            HomeScreen(navController)
        }
        composable("detection") {
            DetectionScreen()
        }

        composable("history") {
            HistoryScreen()
        }

        composable("settings") {
            SettingsScreen()
        }

        composable("result") {
            ResultScreen()
        }
    }
}

