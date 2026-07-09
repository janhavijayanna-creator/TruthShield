package com.example.truthshield.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.DisplayMetrics
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.truthshield.R

class ForegroundCaptureService : Service() {

    companion object {

        const val CHANNEL_ID = "truthshield_capture"

        const val NOTIFICATION_ID = 101

        const val ACTION_START =
            "truthshield.action.START"

        const val ACTION_CAPTURE =
            "truthshield.action.CAPTURE"

        const val ACTION_STOP =
            "truthshield.action.STOP"
    }

    private var projection: MediaProjection? = null

    private var imageReader: ImageReader? = null

    private var virtualDisplay: VirtualDisplay? = null

    private var callbackRegistered = false

    private var width = 0
    private var height = 0
    private var density = 0
    override fun onCreate() {
        super.onCreate()

        Log.d("TruthShield", "ForegroundCaptureService created")

        createNotificationChannel()

        startForegroundNotification()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        when (intent?.action) {

            ACTION_START -> {

                initializeProjection()

                initializeCaptureObjects()
            }

            ACTION_CAPTURE -> {

                if (projection == null) {

                    initializeProjection()

                    initializeCaptureObjects()
                }

                if (
                    projection != null &&
                    imageReader != null &&
                    virtualDisplay != null
                ) {

                    ScreenCaptureManager.captureScreen(
                        imageReader!!
                    )

                } else {

                    Log.e(
                        "TruthShield",
                        "Capture objects not initialized"
                    )
                }
            }

            ACTION_STOP -> {

                stopSelf()
            }
        }

        return START_STICKY
    }

    private fun initializeProjection() {

        if (projection != null)
            return

        if (!CapturePermissionHolder.hasPermission()) {

            Log.e(
                "TruthShield",
                "Permission missing"
            )

            return
        }

        try {

            val manager =
                getSystemService(
                    Context.MEDIA_PROJECTION_SERVICE
                ) as MediaProjectionManager

            projection =
                manager.getMediaProjection(

                    CapturePermissionHolder.getResultCode(),

                    CapturePermissionHolder.getPermissionIntent()!!

                )

            if (!callbackRegistered) {

                projection!!.registerCallback(

                    object : MediaProjection.Callback() {

                        override fun onStop() {

                            super.onStop()

                            Log.d(
                                "TruthShield",
                                "Projection stopped"
                            )

                            releaseCaptureObjects()

                            projection = null

                            CapturePermissionHolder.clearProjection()
                        }

                    },

                    Handler(Looper.getMainLooper())
                )

                callbackRegistered = true
            }

        } catch (e: Exception) {

            Log.e(
                "TruthShield",
                "Projection init failed",
                e
            )
        }
    }
    private fun initializeCaptureObjects() {

        if (
            projection == null ||
            imageReader != null ||
            virtualDisplay != null
        ) return

        val metrics: DisplayMetrics =
            resources.displayMetrics

        width = metrics.widthPixels
        height = metrics.heightPixels
        density = metrics.densityDpi

        imageReader = ImageReader.newInstance(
            width,
            height,
            android.graphics.PixelFormat.RGBA_8888,
            2
        )

        virtualDisplay = projection!!.createVirtualDisplay(
            "TruthShield",
            width,
            height,
            density,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            imageReader!!.surface,
            null,
            null
        )

        Log.d(
            "TruthShield",
            "VirtualDisplay initialized"
        )
    }

    private fun releaseCaptureObjects() {

        try {
            virtualDisplay?.release()
        } catch (_: Exception) {
        }

        try {
            imageReader?.close()
        } catch (_: Exception) {
        }

        virtualDisplay = null
        imageReader = null
    }

    override fun onDestroy() {

        releaseCaptureObjects()

        try {
            projection?.stop()
        } catch (_: Exception) {
        }

        projection = null
        callbackRegistered = false

        stopForeground(STOP_FOREGROUND_REMOVE)

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startForegroundNotification() {

        val notification: Notification =
            NotificationCompat.Builder(
                this,
                CHANNEL_ID
            )
                .setSmallIcon(R.drawable.ic_capture)
                .setContentTitle("TruthShield")
                .setContentText("Monitoring Shorts/Reels")
                .setOngoing(true)
                .setSilent(true)
                .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            )

        } else {

            startForeground(
                NOTIFICATION_ID,
                notification
            )
        }
    }

    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                "TruthShield Capture",
                NotificationManager.IMPORTANCE_LOW
            )

            getSystemService(
                NotificationManager::class.java
            ).createNotificationChannel(channel)
        }
    }
}