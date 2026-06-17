package com.example.truthshield

import com.example.truthshield.ui.screens.HomeScreen
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.truthshield.ui.theme.TruthShieldTheme
import com.example.truthshield.navigation.NavGraph
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import android.content.Intent
import com.example.truthshield.service.OverlayWidgetService
import android.net.Uri
import android.provider.Settings


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //startService(
          //  Intent(
            //    this,
              //  OverlayWidgetService::class.java
            // )
        // )
        val db = FirebaseFirestore.getInstance()

        val detection = hashMapOf(
            "verdict" to "AI Generated",
            "confidence" to 87
        )
        if (!Settings.canDrawOverlays(this)) {

            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )

            startActivity(intent)

        } else {

            startService(
                Intent(
                    this,
                    OverlayWidgetService::class.java
                )
            )
        }

        db.collection("detections")
            .add(detection)
        FirebaseApp.initializeApp(this)
        enableEdgeToEdge()
        setContent {
            TruthShieldTheme {
                NavGraph()
            }
        }
    }
}




