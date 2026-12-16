package com.lassehartmann.sleeperagent.wear

import android.util.Log
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import com.lassehartmann.sleeperagent.data.SleeperPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

class SleeperWearListenerService : WearableListenerService() {

    override fun onMessageReceived(messageEvent: MessageEvent) {
        if (messageEvent.path != WearPaths.PAUSE_MUSIC) return

        val source = WearPaths.parseTriggerSource(messageEvent.data)
        val receivedAt = System.currentTimeMillis()
        Log.i(TAG, "Received ${WearPaths.PAUSE_MUSIC} from ${messageEvent.sourceNodeId} (source=$source)")

        MediaPauseController(applicationContext).pauseMedia()

        // WearableListenerService invokes callbacks on a background HandlerThread; persist
        // synchronously with a short bound so DataStore flushes before the service can unbind.
        runBlocking(Dispatchers.IO) {
            withTimeoutOrNull(PERSIST_TIMEOUT_MS) {
                SleeperPreferences(applicationContext).recordPauseTrigger(receivedAt, source)
            }
        }
    }

    override fun onDataChanged(dataEvents: DataEventBuffer) {
        var latestArmed: Boolean? = null
        var latestUpdatedAt = Long.MIN_VALUE

        for (event in dataEvents) {
            if (event.type != DataEvent.TYPE_CHANGED) continue
            if (event.dataItem.uri.path != WearPaths.SLEEPER_STATE) continue

            val dataMap = DataMapItem.fromDataItem(event.dataItem).dataMap
            val updatedAt = dataMap.getLong(WearPaths.KEY_UPDATED_AT, 0L)
            if (updatedAt >= latestUpdatedAt) {
                latestUpdatedAt = updatedAt
                latestArmed = dataMap.getBoolean(WearPaths.KEY_ARMED, false)
            }
        }

        val armed = latestArmed ?: return
        Log.i(TAG, "Synced watch armed state: $armed")
        runBlocking(Dispatchers.IO) {
            withTimeoutOrNull(PERSIST_TIMEOUT_MS) {
                SleeperPreferences(applicationContext).setWatchArmed(armed)
            }
        }
    }

    private companion object {
        const val TAG = "SleeperWearListener"
        const val PERSIST_TIMEOUT_MS = 3_000L
    }
}
