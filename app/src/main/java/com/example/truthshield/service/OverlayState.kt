package com.example.truthshield.service

object OverlayState {

    const val IDLE = 0
    const val ANALYZING = 1
    const val HUMAN = 2
    const val AI = 3

    var state = IDLE

    var isAnalyzing = false

    var lastAnalysisTime = 0L

    var lastVideoSignature = ""

    // NEW
    var confidence = 0

    var reason = ""

    var verdict = ""
    var cooldownUntil = 0L
    var wasOnShort = false
}