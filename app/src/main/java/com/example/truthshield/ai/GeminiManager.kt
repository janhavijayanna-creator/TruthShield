package com.example.truthshield.ai

import android.graphics.BitmapFactory
import android.util.Log
import com.example.truthshield.BuildConfig
import com.example.truthshield.service.OverlayState
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import java.io.File

object GeminiManager {

    private val model = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    suspend fun analyzeText(
        text: String
    ): String {

        return try {

            val response = model.generateContent(
                """
                Analyze the following content and determine
                whether it appears AI generated or human written.

                Content:
                $text
                """.trimIndent()
            )

            response.text ?: "No response"

        } catch (e: Exception) {

            android.util.Log.e(
                "Gemini",
                "Analysis failed",
                e
            )

            e.message ?: "Unknown error"
        }

    }

    suspend fun analyzeImage(
        imagePath: String
    ): String {

        val bitmap = BitmapFactory.decodeFile(imagePath)
            ?: return "Error: Unable to read image."

        return try {

            val response = model.generateContent(

                content {

                    image(bitmap)

                    text(
                        """
Analyze this screenshot from Instagram Reels or YouTube Shorts.

Determine whether the visible person or media appears AI-generated or authentic.

Respond exactly in this format:

Verdict: AI-generated or Human-created
Confidence: 0-100
Reason: Brief explanation based on visible evidence.
""".trimIndent()
                    )
                }
            )

            response.text ?: "No response"

        }catch (e: Exception) {

            Log.e("TruthShield", "Analysis failed", e)

            val message = when {

                e.message?.contains("QuotaExceeded", true) == true ||
                        e.message?.contains("quota", true) == true ->
                    "AI service quota reached. Please try again later."

                e.message?.contains("503", true) == true ||
                        e.message?.contains("UNAVAILABLE", true) == true ->
                    "AI service is busy. Please try again."

                e.message?.contains("network", true) == true ->
                    "Check your internet connection."

                else ->
                    "Analysis failed. Please try again."
            }

            return """
Verdict: Service Busy
Confidence: 0
Reason: $message
""".trimIndent()
        }
        finally {
            bitmap.recycle()
        }
    }
}


