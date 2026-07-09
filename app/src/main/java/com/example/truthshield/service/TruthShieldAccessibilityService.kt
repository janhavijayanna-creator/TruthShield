package com.example.truthshield.service

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class TruthShieldAccessibilityService : AccessibilityService() {
    private var lastCaptureRequestTime = 0L
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {

        if (event == null) return

        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED &&
            event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED&&
            event.eventType != AccessibilityEvent.TYPE_VIEW_SCROLLED
        ) {
            return
        }

        // Ignore extra accessibility events while an analysis is running
        if (OverlayState.isAnalyzing) {
            return
        }

        val packageName = event.packageName?.toString() ?: return
        // Only monitor YouTube and Instagram
        if (
            event.eventType == AccessibilityEvent.TYPE_VIEW_SCROLLED &&
            OverlayState.wasOnShort
        ) {

            OverlayState.state = OverlayState.IDLE
            OverlayState.verdict = ""
            OverlayState.reason = ""
            OverlayState.confidence = 0
        }
        val rootNode = rootInActiveWindow
        val isShort =
            isYouTubeShorts(packageName, rootNode) ||
                    isInstagramReels(packageName, rootNode)

        Log.d("TruthShield", "Package = $packageName")
        Log.d("TruthShield", "isShort = $isShort")
        Log.d("TruthShield", "Event = ${event.eventType}")

        if (isShort) {

            // User has just entered Shorts/Reels
            if (!OverlayState.wasOnShort) {

                OverlayState.wasOnShort = true

                OverlayState.state = OverlayState.IDLE
                OverlayState.verdict = ""
                OverlayState.reason = ""
                OverlayState.confidence = 0
            }

            if (!CapturePermissionHolder.hasPermission()) {
                Log.e("TruthShield", "MediaProjection permission not available")
                return
            }

        } else {

            if (packageName == "com.example.truthshield") {
                return
            }

            OverlayState.wasOnShort = false

            OverlayState.state = OverlayState.IDLE
            OverlayState.verdict = ""
            OverlayState.reason = ""
            OverlayState.confidence = 0
        }
    }
    override fun onInterrupt() {
    }

    private fun isYouTubeShorts(
        packageName: String,
        rootNode: AccessibilityNodeInfo?
    ): Boolean {

        if (packageName != "com.google.android.youtube")
            return false

        if (rootNode == null)
            return false

        val signature = buildVideoSignature(rootNode)

        Log.d("TruthShield", "YouTube Signature = $signature")

        return signature.contains("Short", true) ||
                signature.contains("Subscribe", true) ||
                signature.contains("Like", true)
    }

    private fun isInstagramReels(
        packageName: String,
        rootNode: AccessibilityNodeInfo?
    ): Boolean {

        if (packageName != "com.instagram.android")
            return false

        if (rootNode == null)
            return false

        val signature = buildVideoSignature(rootNode)

        Log.d("TruthShield", "Instagram Signature = $signature")

        return signature.contains("Reels", true) ||
                signature.contains("Like", true) ||
                signature.contains("Comment", true) ||
                signature.contains("Share", true) ||
                signature.contains("Send", true)
    }

    private fun containsText(
        node: AccessibilityNodeInfo?,
        textToFind: String
    ): Boolean {

        if (node == null) return false

        val text = node.text?.toString() ?: ""
        val description = node.contentDescription?.toString() ?: ""

        if (
            text.contains(textToFind, true) ||
            description.contains(textToFind, true)
        ) {
            return true
        }

        for (i in 0 until node.childCount) {
            if (containsText(node.getChild(i), textToFind))
                return true
        }

        return false
    }
    private fun buildVideoSignature(
        root: AccessibilityNodeInfo?
    ): String {

        if (root == null)
            return ""

        val builder = StringBuilder()

        collectText(root, builder)

        return builder.toString()
    }
    private fun collectText(
        node: AccessibilityNodeInfo?,
        builder: StringBuilder
    ) {

        if (node == null)
            return

        // Stop once we have enough text
        if (builder.length >= 300)
            return

        node.text?.let {

            if (builder.length < 300) {

                builder.append(it)
                builder.append("|")
            }
        }

        node.contentDescription?.let {

            if (builder.length < 300) {

                builder.append(it)
                builder.append("|")
            }
        }

        for (i in 0 until node.childCount) {

            if (builder.length >= 300)
                return

            collectText(
                node.getChild(i),
                builder
            )
        }
    }

}