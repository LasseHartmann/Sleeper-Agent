package com.lassehartmann.sleeperagent.health

import android.util.Log
import androidx.health.services.client.PassiveListenerService
import androidx.health.services.client.data.UserActivityInfo
import androidx.health.services.client.data.UserActivityState
import com.lassehartmann.sleeperagent.data.WearSleeperPreferences
import com.lassehartmann.sleeperagent.wear.PauseSendResult
import com.lassehartmann.sleeperagent.wear.PhoneMessenger
import com.lassehartmann.sleeperagent.wear.WearPaths
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SleepPassiveListenerService : PassiveListenerService() {

    override fun onUserActivityInfoReceived(info: UserActivityInfo) {
        val state = info.userActivityState
        val isNowAsleep = state == UserActivityState.USER_ACTIVITY_ASLEEP
        val appContext = applicationContext
        Log.i(TAG, "UserActivityInfo received: state=$state asleep=$isNowAsleep")

        dispatchScope.launch {
            stateMutex.withLock {
                val prefs = WearSleeperPreferences(appContext)
                val current = prefs.current()
                val shouldPause = SleepTransitionLogic.shouldTriggerPause(
                    isArmed = current.isArmed,
                    previousWasAsleep = current.lastKnownAsleep,
                    isNowAsleep = isNowAsleep,
                )
                prefs.setLastKnownAsleep(isNowAsleep)

                if (shouldPause) {
                    val result = PhoneMessenger(appContext).sendPause(WearPaths.SOURCE_SLEEP)
                    Log.i(TAG, "Sleep pause dispatch result: $result")
                    if (result is PauseSendResult.Sent) {
                        prefs.recordTrigger(System.currentTimeMillis())
                    }
                }
            }
        }
    }

    override fun onPermissionLost() {
        val appContext = applicationContext
        Log.w(TAG, "Health Services permission lost; disarming")

        dispatchScope.launch {
            stateMutex.withLock {
                WearSleeperPreferences(appContext).setArmed(false)
                PhoneMessenger(appContext).syncArmedState(false)
            }
        }
    }

    private companion object {
        const val TAG = "SleepPassiveService"

        // Outlives individual IPC binds so an in-flight Data Layer send is not cancelled on unbind.
        val dispatchScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val stateMutex = Mutex()
    }
}
