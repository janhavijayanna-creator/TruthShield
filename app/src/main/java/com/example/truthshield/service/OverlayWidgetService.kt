package com.example.truthshield.service

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import com.example.truthshield.R
import android.widget.Button
import android.widget.Toast
import com.example.truthshield.MainActivity

class OverlayWidgetService : Service() {

    private lateinit var windowManager: WindowManager
    private var overlayView: View? = null

    override fun onCreate() {
        super.onCreate()

        overlayView =
            LayoutInflater.from(this)
                .inflate(R.layout.overlay_widget, null)
        val button =
            overlayView?.findViewById<Button>(
                R.id.floatingButton
            )

        button?.setOnClickListener {

            val intent = Intent(
                this,
                MainActivity::class.java
            )

            intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
            )

            startActivity(intent)
        }

        windowManager =
            getSystemService(WINDOW_SERVICE) as WindowManager

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.TOP or Gravity.END

        windowManager.addView(
            overlayView,
            params
        )
    }

    override fun onDestroy() {
        super.onDestroy()

        overlayView?.let {
            windowManager.removeView(it)
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}