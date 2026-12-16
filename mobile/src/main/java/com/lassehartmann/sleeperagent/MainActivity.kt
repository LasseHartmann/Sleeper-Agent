package com.lassehartmann.sleeperagent

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lassehartmann.sleeperagent.ui.MobileDashboardScreen
import com.lassehartmann.sleeperagent.ui.MobileViewModel
import com.lassehartmann.sleeperagent.ui.theme.NothingTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MobileViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)

        setContent {
            NothingTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                MobileDashboardScreen(
                    state = state,
                    onRefreshLink = { viewModel.refreshWearLink() },
                    onOpenBatterySettings = ::openBatteryOptimizationSettings,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshWearLink()
    }

    private fun openBatteryOptimizationSettings() {
        // Play-safe standard system settings screen (no REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).
        val batteryIntent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        val opened = runCatching { startActivity(batteryIntent) }.isSuccess
        if (!opened) {
            val detailsIntent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", packageName, null),
            )
            runCatching { startActivity(detailsIntent) }
        }
    }
}
