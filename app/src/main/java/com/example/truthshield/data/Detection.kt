package com.example.truthshield.data

data class Detection(
    val verdict: String = "",
    val confidence: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)
