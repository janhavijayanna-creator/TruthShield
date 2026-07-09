package com.example.truthshield.service

import android.content.Intent
import android.media.projection.MediaProjection

object CapturePermissionHolder {

    private var resultCode: Int = 0
    private var permissionIntent: Intent? = null

    var mediaProjection: MediaProjection? = null
        private set

    fun setPermission(
        code: Int,
        data: Intent
    ) {
        resultCode = code
        permissionIntent = data
    }

    fun hasPermission(): Boolean {
        return permissionIntent != null
    }

    fun getResultCode(): Int {
        return resultCode
    }

    fun getPermissionIntent(): Intent? {
        return permissionIntent
    }

    fun setMediaProjection(projection: MediaProjection?) {
        mediaProjection = projection
    }
    fun clearProjection() {
        try {
            mediaProjection?.stop()
        } catch (_: Exception) {
        }

        mediaProjection = null
    }

    fun clearAll() {

        clearProjection()

        permissionIntent = null
        resultCode = 0
    }
}