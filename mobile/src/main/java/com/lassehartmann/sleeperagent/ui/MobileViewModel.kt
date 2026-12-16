package com.lassehartmann.sleeperagent.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lassehartmann.sleeperagent.data.SleeperPreferences
import com.lassehartmann.sleeperagent.data.WearLinkRepository
import com.lassehartmann.sleeperagent.wear.WearPaths
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MobileUiState(
    val isWatchArmed: Boolean = false,
    val isCheckingLink: Boolean = true,
    val connectedWatchName: String? = null,
    val lastTriggerEpochMillis: Long? = null,
    val lastTriggerSource: String = WearPaths.SOURCE_SLEEP,
) {
    val isLinked: Boolean get() = connectedWatchName != null
}

class MobileViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = SleeperPreferences(application)
    private val linkRepository = WearLinkRepository(application)

    private val _uiState = MutableStateFlow(MobileUiState())
    val uiState: StateFlow<MobileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferences.state.collect { persisted ->
                _uiState.update { state ->
                    state.copy(
                        isWatchArmed = persisted.isWatchArmed,
                        lastTriggerEpochMillis = persisted.lastTriggerEpochMillis,
                        lastTriggerSource = persisted.lastTriggerSource,
                    )
                }
            }
        }
    }

    fun refreshWearLink() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingLink = true) }
            val snapshot = linkRepository.fetchSnapshot()
            snapshot.syncedArmedState?.let { armed ->
                preferences.setWatchArmed(armed)
            }
            _uiState.update { state ->
                state.copy(
                    isCheckingLink = false,
                    connectedWatchName = snapshot.connectedNodeName,
                    isWatchArmed = snapshot.syncedArmedState ?: state.isWatchArmed,
                )
            }
        }
    }
}
