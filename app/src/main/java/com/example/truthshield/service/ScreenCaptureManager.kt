package com.example.truthshield.service

import android.content.Context
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.truthshield.ai.GeminiManager
import com.example.truthshield.ai.ResultParser
import com.example.truthshield.repository.DetectionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

object ScreenCaptureManager {

    private const val TAG = "TruthShield"
    fun captureScreen(
        imageReader: ImageReader
    ) {

        Log.d(TAG, "captureScreen()")

        val context = AppContextHolder.context

        Handler(Looper.getMainLooper()).postDelayed({

            val image = imageReader.acquireLatestImage()

            if (image == null) {

                Log.e(TAG, "No image captured")

                OverlayState.state = OverlayState.IDLE
                OverlayState.isAnalyzing = false

                return@postDelayed
            }

            val metrics = context.resources.displayMetrics

            processCapturedImage(
                context,
                image,
                metrics.widthPixels,
                metrics.heightPixels
            )

        }, 50)
    }

    private fun processCapturedImage(
        context: Context,
        image: Image,
        width: Int,
        height: Int
    ) {

        CoroutineScope(Dispatchers.Default).launch {

            try {

                val plane = image.planes[0]

                val buffer = plane.buffer

                val pixelStride = plane.pixelStride

                val rowStride = plane.rowStride

                val rowPadding =
                    rowStride - pixelStride * width

                val bitmap = Bitmap.createBitmap(
                    width + rowPadding / pixelStride,
                    height,
                    Bitmap.Config.ARGB_8888
                )

                bitmap.copyPixelsFromBuffer(buffer)

                val croppedBitmap = Bitmap.createBitmap(
                    bitmap,
                    0,
                    0,
                    width,
                    height
                )

                val file = File(
                    context.filesDir,
                    "truthshield_capture_${System.currentTimeMillis()}.png"
                )

                FileOutputStream(file).use {

                    croppedBitmap.compress(
                        Bitmap.CompressFormat.JPEG,
                        95,
                        it
                    )
                }

                ScreenshotData.imageCaptured = true
                ScreenshotData.screenshotPath = file.absolutePath

                Log.d(TAG, "Screenshot saved")

                bitmap.recycle()
                croppedBitmap.recycle()

                image.close()

                analyzeScreenshot(file)

            } catch (e: Exception) {

                Log.e(
                    TAG,
                    "Capture failed",
                    e
                )

                try {
                    image.close()
                } catch (_: Exception) {
                }

                OverlayState.state = OverlayState.IDLE
                OverlayState.isAnalyzing = false
                ScreenshotData.imageCaptured = false
            }
        }
    }

    private fun analyzeScreenshot(
        file: File
    ) {

        CoroutineScope(Dispatchers.IO).launch {

            try {

                Log.d(TAG, "Sending screenshot to Gemini...")

                val result =
                    GeminiManager.analyzeImage(
                        file.absolutePath
                    )
                if (result.contains("Gemini Busy", true) ||
                    result.contains("quota", true)) {

                    OverlayState.verdict = "Gemini Busy"
                    OverlayState.confidence = 0
                    OverlayState.reason =
                        "API limit reached. Please wait a few seconds."

                    OverlayState.state = OverlayState.IDLE
                    OverlayState.isAnalyzing = false
                    ScreenshotData.imageCaptured = false

                    return@launch
                }

                GeminiResultHolder.result = result
                ScreenshotData.analysisResult = result

                Log.d(TAG, "Gemini Result:")
                Log.d(TAG, result)

                val analysis =
                    ResultParser.parse(result)

                OverlayState.verdict =
                    analysis.verdict

                OverlayState.confidence =
                    analysis.confidence
                        .replace("%", "")
                        .trim()
                        .toIntOrNull() ?: 0

                OverlayState.reason =
                    analysis.reason

                if (
                    analysis.verdict.contains(
                        "Human",
                        true
                    )
                ) {

                    OverlayState.state =
                        OverlayState.HUMAN

                } else if (
                    analysis.verdict.contains(
                        "AI",
                        true
                    )
                ) {

                    OverlayState.state =
                        OverlayState.AI

                } else {

                    OverlayState.state =
                        OverlayState.IDLE
                }
                OverlayState.cooldownUntil =
                    System.currentTimeMillis() + 5000
                OverlayState.isAnalyzing = false
                OverlayState.lastAnalysisTime =
                    System.currentTimeMillis()
                ScreenshotData.imageCaptured = false

                DetectionRepository().saveDetection(

                    verdict = analysis.verdict,

                    confidence = OverlayState.confidence,

                    reason = analysis.reason,

                    screenshotPath = file.absolutePath,

                    appName = "Short Video",

                    onSuccess = {

                        Log.d(
                            TAG,
                            "Saved to Firestore"
                        )

                    },

                    onFailure = {

                        Log.e(
                            TAG,
                            "Firestore Error",
                            it
                        )
                    }

                )

            } catch (e: Exception) {

                if (e.message?.contains("Quota", true) == true) {

                    OverlayState.state = OverlayState.IDLE
                    OverlayState.reason = "Gemini quota exceeded"
                    OverlayState.isAnalyzing = false
                    ScreenshotData.imageCaptured = false

                    Log.e(TAG, "Gemini quota exceeded")

                    return@launch

                    }
                Log.e(TAG, "Gemini analysis failed", e)

                OverlayState.state = OverlayState.IDLE
                OverlayState.isAnalyzing = false
                ScreenshotData.imageCaptured = false
            }
        }
    }
}




