package com.lassehartmann.sleeperagent.wear

import android.content.Context
import android.util.Log
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

sealed interface PauseSendResult {
    data class Sent(val nodeCount: Int) : PauseSendResult
    data object NoConnectedPhone : PauseSendResult
    data class Failed(val error: Throwable) : PauseSendResult
}

class PhoneMessenger(context: Context) {
    private val appContext = context.applicationContext
    private val nodeClient = Wearable.getNodeClient(appContext)
    private val messageClient = Wearable.getMessageClient(appContext)
    private val dataClient = Wearable.getDataClient(appContext)

    suspend fun sendPause(source: String): PauseSendResult {
        return try {
            val nodes = withTimeoutOrNull(IPC_TIMEOUT_MS) {
                nodeClient.connectedNodes.await()
            } ?: return PauseSendResult.Failed(IllegalStateException("Timed out querying nodes"))

            if (nodes.isEmpty()) {
                return PauseSendResult.NoConnectedPhone
            }

            val payload = source.encodeToByteArray()
            var sentCount = 0
            var lastError: Throwable? = null
            for (node in nodes) {
                try {
                    withTimeoutOrNull(IPC_TIMEOUT_MS) {
                        messageClient.sendMessage(node.id, WearPaths.PAUSE_MUSIC, payload).await()
                    } ?: throw IllegalStateException("Timed out sending message to ${node.id}")
                    sentCount++
                } catch (ce: CancellationException) {
                    throw ce
                } catch (t: Throwable) {
                    Log.w(TAG, "Failed to send pause to node ${node.displayName}", t)
                    lastError = t
                }
            }

            if (sentCount > 0) {
                PauseSendResult.Sent(sentCount)
            } else {
                PauseSendResult.Failed(lastError ?: IllegalStateException("No node accepted pause"))
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to dispatch pause message", t)
            PauseSendResult.Failed(t)
        }
    }

    suspend fun syncArmedState(armed: Boolean) {
        try {
            val request = PutDataMapRequest.create(WearPaths.SLEEPER_STATE).apply {
                dataMap.putBoolean(WearPaths.KEY_ARMED, armed)
                dataMap.putLong(WearPaths.KEY_UPDATED_AT, System.currentTimeMillis())
            }.asPutDataRequest().setUrgent()

            withTimeoutOrNull(IPC_TIMEOUT_MS) {
                dataClient.putDataItem(request).await()
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to sync armed state ($armed) to phone", t)
        }
    }

    private companion object {
        const val TAG = "PhoneMessenger"
        const val IPC_TIMEOUT_MS = 8_000L
    }
}
