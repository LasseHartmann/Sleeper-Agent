package com.lassehartmann.sleeperagent.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.tooling.preview.devices.WearDevices
import androidx.compose.ui.tooling.preview.Preview
import com.lassehartmann.sleeperagent.R
import com.lassehartmann.sleeperagent.ui.theme.DotMatrixFontFamily
import com.lassehartmann.sleeperagent.ui.theme.NothingColors
import com.lassehartmann.sleeperagent.ui.theme.NothingWearTheme

@Composable
fun WearHomeScreen(
    state: WearUiState,
    isPermissionPermanentlyDenied: Boolean,
    onToggleArmed: () -> Unit,
    onTestPause: () -> Unit,
    onConfirmRationale: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismissRationale: () -> Unit,
) {
    AppScaffold(
        modifier = Modifier.background(NothingColors.Black),
        containerColor = NothingColors.Black,
    ) {
        if (state.showRationale) {
            PermissionRationaleContent(
                permanentlyDenied = isPermissionPermanentlyDenied,
                onConfirm = onConfirmRationale,
                onOpenSettings = onOpenSettings,
                onDismiss = onDismissRationale,
            )
        } else {
            MainControlContent(
                state = state,
                onToggleArmed = onToggleArmed,
                onTestPause = onTestPause,
            )
        }
    }
}

@Composable
private fun MainControlContent(
    state: WearUiState,
    onToggleArmed: () -> Unit,
    onTestPause: () -> Unit,
) {
    val pulseTransition = rememberInfiniteTransition(label = "wear_status_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "wear_dot_alpha",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NothingColors.Black)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .alpha(if (state.isArmed) pulseAlpha else 0.45f)
                    .clip(CircleShape)
                    .background(if (state.isArmed) NothingColors.Red else NothingColors.TextSecondary),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(
                    if (state.isArmed) R.string.status_armed else R.string.status_standby,
                ),
                fontFamily = DotMatrixFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                letterSpacing = 1.5.sp,
                color = if (state.isArmed) NothingColors.TextPrimary else NothingColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        val primaryContainer = if (state.isArmed) NothingColors.Red else NothingColors.TextPrimary
        val primaryContent = if (state.isArmed) NothingColors.TextPrimary else NothingColors.Black

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(CircleShape)
                .background(primaryContainer)
                .alpha(if (state.isBusy) 0.6f else 1f)
                .clickable(
                    enabled = !state.isBusy,
                    role = Role.Button,
                    onClick = onToggleArmed,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(
                    if (state.isArmed) R.string.action_disarm else R.string.action_arm,
                ),
                fontFamily = DotMatrixFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                letterSpacing = 1.5.sp,
                color = primaryContent,
                maxLines = 1,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .height(34.dp)
                .clip(CircleShape)
                .background(NothingColors.Surface)
                .border(1.dp, NothingColors.Border, CircleShape)
                .alpha(if (state.isBusy) 0.6f else 1f)
                .clickable(
                    enabled = !state.isBusy,
                    role = Role.Button,
                    onClick = onTestPause,
                )
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.action_test_pause),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                letterSpacing = 0.8.sp,
                color = NothingColors.TextPrimary,
                maxLines = 1,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        val feedbackRes = state.feedbackResId
        Text(
            text = if (feedbackRes != null) stringResource(feedbackRes) else "",
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            letterSpacing = 0.6.sp,
            color = if (state.feedbackIsError) NothingColors.Red else NothingColors.TextSecondary,
            textAlign = TextAlign.Center,
            maxLines = 2,
            modifier = Modifier.height(16.dp),
        )
    }
}

@Composable
private fun PermissionRationaleContent(
    permanentlyDenied: Boolean,
    onConfirm: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NothingColors.Black)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.rationale_title),
            fontFamily = DotMatrixFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            letterSpacing = 1.sp,
            color = NothingColors.TextPrimary,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.rationale_body),
            fontFamily = FontFamily.SansSerif,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            color = NothingColors.TextSecondary,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(12.dp))

        WearPillButton(
            label = stringResource(
                if (permanentlyDenied) R.string.rationale_settings else R.string.rationale_continue,
            ),
            containerColor = NothingColors.Red,
            contentColor = NothingColors.TextPrimary,
            borderColor = null,
            onClick = if (permanentlyDenied) onOpenSettings else onConfirm,
        )

        Spacer(modifier = Modifier.height(8.dp))

        WearPillButton(
            label = stringResource(R.string.rationale_cancel),
            containerColor = NothingColors.Surface,
            contentColor = NothingColors.TextSecondary,
            borderColor = NothingColors.Border,
            onClick = onDismiss,
        )
    }
}

@Composable
private fun WearPillButton(
    label: String,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color?,
    onClick: () -> Unit,
) {
    val borderModifier = if (borderColor != null) {
        Modifier.border(1.dp, borderColor, CircleShape)
    } else {
        Modifier
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .clip(CircleShape)
            .background(containerColor)
            .then(borderModifier)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            letterSpacing = 0.8.sp,
            color = contentColor,
            maxLines = 1,
        )
    }
}

@Preview(device = WearDevices.LARGE_ROUND, showSystemUi = true)
@Composable
private fun WearHomeArmedPreview() {
    NothingWearTheme {
        WearHomeScreen(
            state = WearUiState(isArmed = true),
            isPermissionPermanentlyDenied = false,
            onToggleArmed = {},
            onTestPause = {},
            onConfirmRationale = {},
            onOpenSettings = {},
            onDismissRationale = {},
        )
    }
}

@Preview(device = WearDevices.LARGE_ROUND, showSystemUi = true)
@Composable
private fun WearHomeStandbyPreview() {
    NothingWearTheme {
        WearHomeScreen(
            state = WearUiState(isArmed = false),
            isPermissionPermanentlyDenied = false,
            onToggleArmed = {},
            onTestPause = {},
            onConfirmRationale = {},
            onOpenSettings = {},
            onDismissRationale = {},
        )
    }
}
