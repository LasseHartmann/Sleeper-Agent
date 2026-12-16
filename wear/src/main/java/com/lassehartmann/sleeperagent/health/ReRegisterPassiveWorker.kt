package com.lassehartmann.sleeperagent.health

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.lassehartmann.sleeperagent.data.WearSleeperPreferences
import com.lassehartmann.sleeperagent.wear.PhoneMessenger

class ReRegisterPassiveWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = WearSleeperPreferences(applicationContext)
        val messenger = PhoneMessenger(applicationContext)
        val current = prefs.current()

        if (!current.isArmed) {
            messenger.syncArmedState(false)
            return Result.success()
        }

        val hasPermission = ContextCompat.checkSelfPermission(
            applicationContext,
            Manifest.permission.ACTIVITY_RECOGNITION,
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            prefs.setArmed(false)
            messenger.syncArmedState(false)
            return Result.success()
        }

        return when (val result = PassiveMonitoringManager(applicationContext).register()) {
            ArmResult.Armed -> {
                messenger.syncArmedState(true)
                Log.i(TAG, "Re-registered passive sleep listener after boot")
                Result.success()
            }

            ArmResult.PermissionMissing,
            ArmResult.Unsupported,
            -> {
                prefs.setArmed(false)
                messenger.syncArmedState(false)
                Result.success()
            }

            is ArmResult.Failed -> {
                Log.w(TAG, "Retrying passive listener re-registration after boot", result.error)
                if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.failure()
            }
        }
    }

    companion object {
        const val UNIQUE_WORK_NAME = "re_register_passive_sleep_listener"
        private const val TAG = "ReRegisterPassiveWkr"
        private const val MAX_ATTEMPTS = 3
    }
}
