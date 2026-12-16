package com.lassehartmann.sleeperagent

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lassehartmann.sleeperagent.ui.WearHomeScreen
import com.lassehartmann.sleeperagent.ui.WearViewModel
import com.lassehartmann.sleeperagent.ui.theme.NothingWearTheme

class MainActivity : ComponentActivity() {
    private val viewModel: WearViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            NothingWearTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission(),
                ) { granted ->
                    viewModel.onPermissionResult(granted)
                }

                val hasPermission = hasActivityRecognitionPermission()
                val permanentlyDenied = !hasPermission &&
                    state.hasRequestedPermission &&
                    !ActivityCompat.shouldShowRequestPermissionRationale(
                        this,
                        Manifest.permission.ACTIVITY_RECOGNITION,
                    )

                WearHomeScreen(
                    state = state,
                    isPermissionPermanentlyDenied = permanentlyDenied,
                    onToggleArmed = {
                        if (state.isArmed) {
                            viewModel.disarm()
                        } else if (hasActivityRecognitionPermission()) {
                            viewModel.arm()
                        } else {
                            viewModel.showPermissionRationale()
                        }
                    },
                    onTestPause = { viewModel.sendTestPause() },
                    onConfirmRationale = {
                        viewModel.onPermissionPromptLaunched()
                        permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                    },
                    onOpenSettings = {
                        viewModel.dismissPermissionRationale()
                        openAppSettings()
                    },
                    onDismissRationale = { viewModel.dismissPermissionRationale() },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onPermissionStatusChecked(hasActivityRecognitionPermission())
    }

    private fun hasActivityRecognitionPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACTIVITY_RECOGNITION,
        ) == PackageManager.PERMISSION_GRANTED

    private fun openAppSettings() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", packageName, null),
        )
        runCatching { startActivity(intent) }
    }
}
