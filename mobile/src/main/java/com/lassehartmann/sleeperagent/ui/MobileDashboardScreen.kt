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
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lassehartmann.sleeperagent.BuildConfig
import com.lassehartmann.sleeperagent.R
import com.lassehartmann.sleeperagent.ui.theme.DotMatrixFontFamily
import com.lassehartmann.sleeperagent.ui.theme.NothingColors
import com.lassehartmann.sleeperagent.ui.theme.NothingTheme
import com.lassehartmann.sleeperagent.wear.WearPaths

private val BentoShape = RoundedCornerShape(24.dp)

@Composable
fun MobileDashboardScreen(
    state: MobileUiState,
    onRefreshLink: () -> Unit,
    onOpenBatterySettings: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NothingColors.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
    ) {
        Text(
            text = stringResource(R.string.app_title_upper),
            fontFamily = DotMatrixFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            letterSpacing = 1.5.sp,
            color = NothingColors.TextPrimary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.app_subtitle),
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            letterSpacing = 1.2.sp,
            color = NothingColors.TextSecondary,
        )

        Spacer(modifier = Modifier.height(24.dp))

        StatusHeroCard(isArmed = state.isWatchArmed)

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            WearLinkTile(
                isChecking = state.isCheckingLink,
                isLinked = state.isLinked,
                watchName = state.connectedWatchName,
                onClick = onRefreshLink,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
            LastTriggerTile(
                epochMillis = state.lastTriggerEpochMillis,
                source = state.lastTriggerSource,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        BatterySettingsCard(onOpenBatterySettings = onOpenBatterySettings)

        Spacer(modifier = Modifier.weight(1f, fill = true))
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "${stringResource(R.string.footer_privacy)} · v${BuildConfig.VERSION_NAME}",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            color = NothingColors.TextSecondary.copy(alpha = 0.7f),
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }
}

@Composable
private fun BentoCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val clickModifier = if (onClick != null) {
        Modifier.clickable(role = Role.Button, onClick = onClick)
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .clip(BentoShape)
            .background(NothingColors.Surface)
            .border(1.dp, NothingColors.Border, BentoShape)
            .then(clickModifier)
            .padding(20.dp),
        content = content,
    )
}

@Composable
private fun StatusHeroCard(isArmed: Boolean) {
    val pulseTransition = rememberInfiniteTransition(label = "mobile_status_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "mobile_dot_alpha",
    )

    BentoCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.status_label),
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp,
                color = NothingColors.TextSecondary,
            )
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .alpha(if (isArmed) pulseAlpha else 0.35f)
                    .clip(CircleShape)
                    .background(if (isArmed) NothingColors.Red else NothingColors.TextSecondary),
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = stringResource(
                if (isArmed) R.string.status_armed else R.string.status_standby,
            ),
            fontFamily = DotMatrixFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 42.sp,
            letterSpacing = 2.sp,
            color = if (isArmed) NothingColors.TextPrimary else NothingColors.TextSecondary,
            maxLines = 1,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(
                if (isArmed) R.string.status_armed_desc else R.string.status_standby_desc,
            ),
            fontFamily = FontFamily.SansSerif,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = NothingColors.TextSecondary,
        )
    }
}

@Composable
private fun WearLinkTile(
    isChecking: Boolean,
    isLinked: Boolean,
    watchName: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BentoCard(modifier = modifier, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.tile_wear_link),
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                color = NothingColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isLinked -> NothingColors.Red
                            else -> NothingColors.Border
                        },
                    ),
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = stringResource(
                when {
                    isChecking -> R.string.link_checking
                    isLinked -> R.string.link_linked
                    else -> R.string.link_offline
                },
            ),
            fontFamily = DotMatrixFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            letterSpacing = 1.sp,
            color = if (isLinked) NothingColors.TextPrimary else NothingColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = watchName ?: stringResource(R.string.link_no_device),
            fontFamily = FontFamily.SansSerif,
            fontSize = 12.sp,
            color = NothingColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.weight(1f, fill = true))
        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.link_tap_refresh),
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            color = NothingColors.TextSecondary.copy(alpha = 0.65f),
            maxLines = 1,
        )
    }
}

@Composable
private fun LastTriggerTile(
    epochMillis: Long?,
    source: String,
    modifier: Modifier = Modifier,
) {
    val formatted = epochMillis?.let { TriggerTimeFormatter.format(it) }
    val sourceLabel = stringResource(
        if (source == WearPaths.SOURCE_TEST) R.string.trigger_source_test else R.string.trigger_source_sleep,
    )

    BentoCard(modifier = modifier) {
        Text(
            text = stringResource(R.string.tile_last_trigger),
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            letterSpacing = 1.sp,
            color = NothingColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = formatted?.timeText ?: stringResource(R.string.trigger_never_time),
            fontFamily = DotMatrixFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            letterSpacing = 1.2.sp,
            color = if (formatted != null) NothingColors.TextPrimary else NothingColors.TextSecondary,
            maxLines = 1,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (formatted != null) {
                "${formatted.dateLabel} · $sourceLabel"
            } else {
                stringResource(R.string.trigger_never_meta)
            },
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = NothingColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun BatterySettingsCard(onOpenBatterySettings: () -> Unit) {
    BentoCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.tile_background),
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            letterSpacing = 1.2.sp,
            color = NothingColors.TextSecondary,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = stringResource(R.string.battery_desc),
            fontFamily = FontFamily.SansSerif,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = NothingColors.TextSecondary,
        )

        Spacer(modifier = Modifier.height(18.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(CircleShape)
                .background(NothingColors.Black)
                .border(1.dp, NothingColors.Border, CircleShape)
                .clickable(role = Role.Button, onClick = onOpenBatterySettings),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(NothingColors.Red),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.action_battery_settings),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    letterSpacing = 1.2.sp,
                    color = NothingColors.TextPrimary,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun MobileDashboardArmedPreview() {
    NothingTheme {
        MobileDashboardScreen(
            state = MobileUiState(
                isWatchArmed = true,
                isCheckingLink = false,
                connectedWatchName = "Xiaomi Watch 2",
                lastTriggerEpochMillis = 1_765_895_400_000L,
                lastTriggerSource = WearPaths.SOURCE_SLEEP,
            ),
            onRefreshLink = {},
            onOpenBatterySettings = {},
        )
    }
}
