package com.lassehartmann.sleeperagent.wear

import android.content.Context
import android.media.AudioManager
import android.os.SystemClock
import android.util.Log
import android.view.KeyEvent

class MediaPauseController(context: Context) {
    private val audioManager = context.applicationContext.getSystemService(AudioManager::class.java)

    fun pauseMedia() {
        val manager = audioManager
        if (manager == null) {
            Log.w(TAG, "AudioManager unavailable; cannot dispatch pause media key")
            return
        }

        val eventTime = SystemClock.uptimeMillis()
        val downEvent = KeyEvent(
            eventTime,
            eventTime,
            KeyEvent.ACTION_DOWN,
            KeyEvent.KEYCODE_MEDIA_PAUSE,
            0,
        )
        val upEvent = KeyEvent(
            eventTime,
            eventTime,
            KeyEvent.ACTION_UP,
            KeyEvent.KEYCODE_MEDIA_PAUSE,
            0,
        )

        manager.dispatchMediaKeyEvent(downEvent)
        manager.dispatchMediaKeyEvent(upEvent)
        Log.i(TAG, "Dispatched KEYCODE_MEDIA_PAUSE (DOWN + UP)")
    }

    private companion object {
        const val TAG = "MediaPauseController"
    }
}
