package com.lassehartmann.sleeperagent.data

import android.content.Context
import android.net.Uri
import android.util.Log
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.Wearable
import com.lassehartmann.sleeperagent.wear.WearPaths
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

data class WearLinkSnapshot(
    val connectedNodeName: String?,
    val syncedArmedState: Boolean?,
)

class WearLinkRepository(context: Context) {
    private val appContext = context.applicationContext
    private val nodeClient = Wearable.getNodeClient(appContext)
    private val dataClient = Wearable.getDataClient(appContext)

    suspend fun fetchSnapshot(): WearLinkSnapshot {
        val nodeName = fetchConnectedNodeName()
        val armed = fetchSyncedArmedState()
        return WearLinkSnapshot(
            connectedNodeName = nodeName,
            syncedArmedState = armed,
        )
    }

    private suspend fun fetchConnectedNodeName(): String? {
        return try {
            val nodes = withTimeoutOrNull(IPC_TIMEOUT_MS) {
                nodeClient.connectedNodes.await()
            }.orEmpty()
            val preferred = nodes.firstOrNull { it.isNearby } ?: nodes.firstOrNull()
            preferred?.displayName?.takeIf { it.isNotBlank() } ?: preferred?.id
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Log.w(TAG, "Unable to query connected Wear nodes", t)
            null
        }
    }

    private suspend fun fetchSyncedArmedState(): Boolean? {
        return try {
            val uri = Uri.parse("wear://*${WearPaths.SLEEPER_STATE}")
            val buffer = withTimeoutOrNull(IPC_TIMEOUT_MS) {
                dataClient.getDataItems(uri, DataClient.FILTER_LITERAL).await()
            } ?: return null

            buffer.use { items ->
                var latestArmed: Boolean? = null
                var latestUpdatedAt = Long.MIN_VALUE
                for (item in items) {
                    val map = DataMapItem.fromDataItem(item).dataMap
                    val updatedAt = map.getLong(WearPaths.KEY_UPDATED_AT, 0L)
                    if (updatedAt >= latestUpdatedAt) {
                        latestUpdatedAt = updatedAt
                        latestArmed = map.getBoolean(WearPaths.KEY_ARMED, false)
                    }
                }
                latestArmed
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Log.w(TAG, "Unable to query synced watch armed state", t)
            null
        }
    }

    private companion object {
        const val TAG = "WearLinkRepository"
        const val IPC_TIMEOUT_MS = 5_000L
    }
}
