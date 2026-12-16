package com.lassehartmann.sleeperagent.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.wearSleeperDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sleeper_wear_prefs",
)

data class WearSleeperState(
    val isArmed: Boolean = false,
    val lastKnownAsleep: Boolean = false,
    val lastTriggerEpochMillis: Long? = null,
    val hasRequestedPermission: Boolean = false,
)

class WearSleeperPreferences(context: Context) {
    private val dataStore = context.applicationContext.wearSleeperDataStore

    val state: Flow<WearSleeperState> = dataStore.data.map { prefs ->
        WearSleeperState(
            isArmed = prefs[KEY_IS_ARMED] ?: false,
            lastKnownAsleep = prefs[KEY_LAST_KNOWN_ASLEEP] ?: false,
            lastTriggerEpochMillis = prefs[KEY_LAST_TRIGGER_MS],
            hasRequestedPermission = prefs[KEY_HAS_REQUESTED_PERMISSION] ?: false,
        )
    }

    suspend fun current(): WearSleeperState = state.first()

    suspend fun setArmed(armed: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_IS_ARMED] = armed
            // Reset sleep edge tracking when arming or disarming so a fresh transition always fires.
            prefs[KEY_LAST_KNOWN_ASLEEP] = false
        }
    }

    suspend fun setLastKnownAsleep(asleep: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_LAST_KNOWN_ASLEEP] = asleep
        }
    }

    suspend fun recordTrigger(epochMillis: Long) {
        dataStore.edit { prefs ->
            prefs[KEY_LAST_TRIGGER_MS] = epochMillis
        }
    }

    suspend fun markPermissionRequested() {
        dataStore.edit { prefs ->
            prefs[KEY_HAS_REQUESTED_PERMISSION] = true
        }
    }

    private companion object {
        val KEY_IS_ARMED = booleanPreferencesKey("is_armed")
        val KEY_LAST_KNOWN_ASLEEP = booleanPreferencesKey("last_known_asleep")
        val KEY_LAST_TRIGGER_MS = longPreferencesKey("last_trigger_epoch_ms")
        val KEY_HAS_REQUESTED_PERMISSION = booleanPreferencesKey("has_requested_permission")
    }
}
