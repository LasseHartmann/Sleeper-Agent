package com.lassehartmann.sleeperagent.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lassehartmann.sleeperagent.R
import com.lassehartmann.sleeperagent.data.WearSleeperPreferences
import com.lassehartmann.sleeperagent.health.ArmResult
import com.lassehartmann.sleeperagent.health.PassiveMonitoringManager
import com.lassehartmann.sleeperagent.wear.PauseSendResult
import com.lassehartmann.sleeperagent.wear.PhoneMessenger
import com.lassehartmann.sleeperagent.wear.WearPaths
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WearUiState(
    val isArmed: Boolean = false,
    val isBusy: Boolean = false,
    val hasRequestedPermission: Boolean = false,
    val showRationale: Boolean = false,
    val feedbackResId: Int? = null,
    val feedbackIsError: Boolean = false,
)

class WearViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = WearSleeperPreferences(application)
    private val monitoringManager = PassiveMonitoringManager(application)
    private val phoneMessenger = PhoneMessenger(application)

    private val _uiState = MutableStateFlow(WearUiState())
    val uiState: StateFlow<WearUiState> = _uiState.asStateFlow()

    private var feedbackJob: Job? = null

    init {
        viewModelScope.launch {
            preferences.state.collect { persisted ->
                _uiState.update { state ->
                    state.copy(
                        isArmed = persisted.isArmed,
                        hasRequestedPermission = persisted.hasRequestedPermission,
                    )
                }
            }
        }
    }

    fun onPermissionStatusChecked(hasPermission: Boolean) {
        if (!hasPermission && _uiState.value.isArmed) {
            viewModelScope.launch {
                monitoringManager.unregister()
                preferences.setArmed(false)
                phoneMessenger.syncArmedState(false)
            }
        }
    }

    fun showPermissionRationale() {
        _uiState.update { it.copy(showRationale = true) }
    }

    fun dismissPermissionRationale() {
        _uiState.update { it.copy(showRationale = false) }
    }

    fun onPermissionPromptLaunched() {
        _uiState.update { it.copy(showRationale = false) }
        viewModelScope.launch {
            preferences.markPermissionRequested()
        }
    }

    fun onPermissionResult(granted: Boolean) {
        if (granted) {
            arm()
        } else {
            showFeedback(R.string.feedback_permission_needed, isError = true)
        }
    }

    fun arm() {
        if (_uiState.value.isBusy) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, feedbackResId = null) }
            when (monitoringManager.register()) {
                ArmResult.Armed -> {
                    preferences.setArmed(true)
                    phoneMessenger.syncArmedState(true)
                }

                ArmResult.Unsupported -> {
                    preferences.setArmed(false)
                    phoneMessenger.syncArmedState(false)
                    showFeedback(R.string.feedback_unsupported, isError = true)
                }

                ArmResult.PermissionMissing -> {
                    preferences.setArmed(false)
                    phoneMessenger.syncArmedState(false)
                    _uiState.update { it.copy(showRationale = true) }
                }

                is ArmResult.Failed -> {
                    showFeedback(R.string.feedback_arm_failed, isError = true)
                }
            }
            _uiState.update { it.copy(isBusy = false) }
        }
    }

    fun disarm() {
        if (_uiState.value.isBusy) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, feedbackResId = null) }
            monitoringManager.unregister()
            preferences.setArmed(false)
            phoneMessenger.syncArmedState(false)
            _uiState.update { it.copy(isBusy = false) }
        }
    }

    fun sendTestPause() {
        if (_uiState.value.isBusy) return
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true) }
            when (phoneMessenger.sendPause(WearPaths.SOURCE_TEST)) {
                is PauseSendResult.Sent -> {
                    preferences.recordTrigger(System.currentTimeMillis())
                    showFeedback(R.string.feedback_sent, isError = false)
                }

                PauseSendResult.NoConnectedPhone -> {
                    showFeedback(R.string.feedback_no_phone, isError = true)
                }

                is PauseSendResult.Failed -> {
                    showFeedback(R.string.feedback_failed, isError = true)
                }
            }
            _uiState.update { it.copy(isBusy = false) }
        }
    }

    private fun showFeedback(resId: Int, isError: Boolean) {
        feedbackJob?.cancel()
        _uiState.update { it.copy(feedbackResId = resId, feedbackIsError = isError) }
        feedbackJob = viewModelScope.launch {
            delay(FEEDBACK_DURATION_MS)
            _uiState.update { it.copy(feedbackResId = null) }
        }
    }

    private companion object {
        const val FEEDBACK_DURATION_MS = 3_000L
    }
}
