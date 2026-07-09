package com.example.truthshield.service

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import com.example.truthshield.R

class OverlayWidgetService : Service() {

    private lateinit var windowManager: WindowManager

    private var overlayView: View? = null

    private var statusDot: View? = null
    private var button: TextView? = null

    private var resultCard: LinearLayout? = null
    private var verdictText: TextView? = null
    private var confidenceText: TextView? = null
    private var reasonText: TextView? = null
    private var dropDown: TextView? = null

    private val handler = Handler(Looper.getMainLooper())

    private val overlayUpdater = object : Runnable {

        override fun run() {

            when (OverlayState.state) {

                OverlayState.IDLE -> {

                    statusDot?.background?.setTint(
                        Color.parseColor("#BDBDBD")
                    )
                    resultCard?.setBackgroundColor(
                        Color.parseColor("#FF2C2C2C")
                    )
                    verdictText?.text = "Waiting..."

                    confidenceText?.text = ""

                    reasonText?.text = ""

                    button?.alpha = 0.45f
                }

                OverlayState.ANALYZING -> {

                    statusDot?.background?.setTint(
                        Color.parseColor("#F4C542")
                    )
                    resultCard?.setBackgroundColor(
                        Color.parseColor("#FFF9A825")
                    )
                    verdictText?.text = "Analyzing..."

                    confidenceText?.text = ""

                    reasonText?.text = ""

                    button?.alpha = 0.70f
                }

                OverlayState.HUMAN -> {

                    statusDot?.background?.setTint(
                        Color.parseColor("#66BB6A")
                    )
                    resultCard?.setBackgroundColor(
                        Color.parseColor("#FF2E7D32")
                    )

                    verdictText?.text =
                        "HUMAN"

                    confidenceText?.text =
                        "Confidence : ${OverlayState.confidence}%"

                    reasonText?.text =
                        OverlayState.reason

                    button?.alpha = 0.70f
                }

                OverlayState.AI -> {

                    statusDot?.background?.setTint(
                        Color.parseColor("#EF5350")
                    )
                    resultCard?.setBackgroundColor(
                        Color.parseColor("#FFC62828")
                    )

                    verdictText?.text =
                        "AI GENERATED"

                    confidenceText?.text =
                        "Confidence : ${OverlayState.confidence}%"

                    reasonText?.text =
                        OverlayState.reason

                    button?.alpha = 0.70f
                }
            }

            handler.postDelayed(this, 100)
        }
    }

    override fun onCreate() {
        super.onCreate()

        overlayView =
            LayoutInflater.from(this)
                .inflate(R.layout.overlay_widget, null)

        overlayView?.setBackgroundColor(Color.TRANSPARENT)

        button =
            overlayView?.findViewById(R.id.floatingButton)

        statusDot =
            overlayView?.findViewById(R.id.statusDot)
        resultCard =
            overlayView?.findViewById(R.id.resultCard)
        verdictText =
            overlayView?.findViewById(R.id.verdict)
        confidenceText =
            overlayView?.findViewById(R.id.confidence)
        reasonText =
            overlayView?.findViewById(R.id.reason)
        dropDown =
            overlayView?.findViewById(R.id.dropDown)

        overlayView?.findViewById<View>(R.id.header)?.setOnClickListener {

            if (resultCard?.visibility == View.VISIBLE) {
                resultCard?.visibility = View.GONE
                dropDown?.text = "▼"
            } else {
                resultCard?.visibility = View.VISIBLE
                dropDown?.text = "▲"
            }
        }

        button?.setOnClickListener {
            val now = System.currentTimeMillis()

            if (now < OverlayState.cooldownUntil) {

                val remaining =
                    ((OverlayState.cooldownUntil - now) / 1000) + 1

                verdictText?.text = "Please wait..."
                confidenceText?.text = ""
                reasonText?.text = "Try again in ${remaining}s"

                return@setOnClickListener
            }

            // Prevent multiple taps while analyzing
            if (OverlayState.isAnalyzing) {
                return@setOnClickListener
            }

            if (!CapturePermissionHolder.hasPermission()) {
                Log.e("TruthShield", "MediaProjection permission not available")
                return@setOnClickListener
            }

            OverlayState.state = OverlayState.ANALYZING
            OverlayState.isAnalyzing = true
            OverlayState.lastAnalysisTime = System.currentTimeMillis()
            val intent = Intent(
                this,
                ForegroundCaptureService::class.java
            ).apply {
                action = ForegroundCaptureService.ACTION_CAPTURE
            }

            startForegroundService(intent)
        }

        windowManager =
            getSystemService(WINDOW_SERVICE) as WindowManager

        val params =
            WindowManager.LayoutParams(

                WindowManager.LayoutParams.WRAP_CONTENT,

                WindowManager.LayoutParams.WRAP_CONTENT,

                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,

                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,

                PixelFormat.TRANSLUCENT
            )
        params.gravity = Gravity.TOP or Gravity.START

        params.x = 10

        params.y = 100
        try {
            windowManager.addView(overlayView, params)
        } catch (e: Exception) {
            Log.e("TruthShield", "Overlay error", e)
        }

        handler.post(overlayUpdater)
    }

    override fun onDestroy() {
        super.onDestroy()

        handler.removeCallbacks(overlayUpdater)

        overlayView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}