package com.example.truthshield

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.example.truthshield.navigation.NavGraph
import com.example.truthshield.service.AppContextHolder
import com.example.truthshield.service.CapturePermissionHolder
import com.example.truthshield.service.ForegroundCaptureService
import com.example.truthshield.service.OverlayWidgetService
import com.example.truthshield.ui.theme.TruthShieldTheme

class MainActivity : ComponentActivity() {

    private val screenCaptureLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == Activity.RESULT_OK &&
                result.data != null
            ) {

                Log.d("TruthShield", "MediaProjection permission granted")

                CapturePermissionHolder.setPermission(
                    result.resultCode,
                    result.data!!
                )

                val intent = Intent(
                    this,
                    ForegroundCaptureService::class.java
                ).apply {
                    action = ForegroundCaptureService.ACTION_START
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startForegroundService(intent)
                } else {
                    startService(intent)
                }

            } else {

                Log.e("TruthShield", "MediaProjection permission denied")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AppContextHolder.context = applicationContext

        enableEdgeToEdge()

        if (!Settings.canDrawOverlays(this)) {

            startActivity(
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
            )

        } else {

            startService(
                Intent(
                    this,
                    OverlayWidgetService::class.java
                )
            )
        }

        if (!CapturePermissionHolder.hasPermission()) {

            val manager =
                getSystemService(MEDIA_PROJECTION_SERVICE)
                        as MediaProjectionManager

            screenCaptureLauncher.launch(
                manager.createScreenCaptureIntent()
            )
        }

        setContent {

            TruthShieldTheme {

                NavGraph(
                    openPreview =
                        intent.getBooleanExtra(
                            "open_preview",
                            false
                        )
                )

            }

        }
    }

    override fun onResume() {
        super.onResume()

        if (Settings.canDrawOverlays(this)) {

            startService(
                Intent(
                    this,
                    OverlayWidgetService::class.java
                )
            )
        }
    }
}