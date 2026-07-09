package com.example.truthshield.data

data class Detection(

    val id: String = "",

    val verdict: String = "",

    val confidence: Int = 0,

    val reason: String = "",

    val screenshotPath: String = "",

    val appName: String = "",

    val timestamp: Long = System.currentTimeMillis()
)