package com.lassehartmann.sleeperagent.health

import android.content.Context
import android.util.Log
import androidx.health.services.client.HealthServices
import androidx.health.services.client.data.PassiveListenerConfig
import androidx.health.services.client.data.UserActivityState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.guava.await

sealed interface ArmResult {
    data object Armed : ArmResult
    data object Unsupported : ArmResult
    data object PermissionMissing : ArmResult
    data class Failed(val error: Throwable) : ArmResult
}

class PassiveMonitoringManager(context: Context) {
    private val appContext = context.applicationContext
    private val passiveClient = HealthServices.getClient(appContext).passiveMonitoringClient

    suspend fun register(): ArmResult {
        return try {
            val capabilities = passiveClient.getCapabilitiesAsync().await()
            val supportedStates = capabilities.supportedUserActivityStates
            Log.i(TAG, "Health Services supportedUserActivityStates=$supportedStates")

            if (supportedStates.isNotEmpty() && UserActivityState.USER_ACTIVITY_ASLEEP !in supportedStates) {
                return ArmResult.Unsupported
            }

            val config = PassiveListenerConfig.builder()
                .setShouldUserActivityInfoBeRequested(true)
                .build()

            passiveClient.setPassiveListenerServiceAsync(
                SleepPassiveListenerService::class.java,
                config,
            ).await()

            Log.i(TAG, "Registered SleepPassiveListenerService for UserActivityInfo")
            ArmResult.Armed
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: SecurityException) {
            ArmResult.PermissionMissing
        } catch (_: UnsupportedOperationException) {
            ArmResult.Unsupported
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to register passive listener service", t)
            ArmResult.Failed(t)
        }
    }

    suspend fun unregister(): Boolean {
        return try {
            passiveClient.clearPassiveListenerServiceAsync().await()
            Log.i(TAG, "Cleared SleepPassiveListenerService")
            true
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to clear passive listener service", t)
            false
        }
    }

    private companion object {
        const val TAG = "PassiveMonitoringMgr"
    }
}
