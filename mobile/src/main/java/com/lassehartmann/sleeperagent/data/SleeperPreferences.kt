package com.lassehartmann.sleeperagent.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lassehartmann.sleeperagent.wear.WearPaths
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.mobileSleeperDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sleeper_mobile_prefs",
)

data class MobileSleeperState(
    val isWatchArmed: Boolean = false,
    val lastTriggerEpochMillis: Long? = null,
    val lastTriggerSource: String = WearPaths.SOURCE_SLEEP,
)

class SleeperPreferences(context: Context) {
    private val dataStore = context.applicationContext.mobileSleeperDataStore

    val state: Flow<MobileSleeperState> = dataStore.data.map { prefs ->
        MobileSleeperState(
            isWatchArmed = prefs[KEY_WATCH_ARMED] ?: false,
            lastTriggerEpochMillis = prefs[KEY_LAST_TRIGGER_MS],
            lastTriggerSource = prefs[KEY_LAST_TRIGGER_SOURCE] ?: WearPaths.SOURCE_SLEEP,
        )
    }

    suspend fun recordPauseTrigger(epochMillis: Long, source: String) {
        dataStore.edit { prefs ->
            prefs[KEY_LAST_TRIGGER_MS] = epochMillis
            prefs[KEY_LAST_TRIGGER_SOURCE] = source
        }
    }

    suspend fun setWatchArmed(armed: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_WATCH_ARMED] = armed
        }
    }

    private companion object {
        val KEY_WATCH_ARMED = booleanPreferencesKey("watch_armed")
        val KEY_LAST_TRIGGER_MS = longPreferencesKey("last_trigger_epoch_ms")
        val KEY_LAST_TRIGGER_SOURCE = stringPreferencesKey("last_trigger_source")
    }
}
