package com.lassehartmann.sleeperagent.ui

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class FormattedTrigger(
    val timeText: String,
    val dateLabel: String,
)

object TriggerTimeFormatter {
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
    private val dateFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.US)

    fun format(
        epochMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): FormattedTrigger {
        val triggerDateTime = Instant.ofEpochMilli(epochMillis).atZone(zoneId)
        val today = Instant.ofEpochMilli(nowMillis).atZone(zoneId).toLocalDate()
        val triggerDate = triggerDateTime.toLocalDate()

        val dateLabel = when (triggerDate) {
            today -> "TODAY"
            today.minusDays(1) -> "YESTERDAY"
            else -> triggerDateTime.format(dateFormatter).uppercase(Locale.US)
        }

        return FormattedTrigger(
            timeText = triggerDateTime.format(timeFormatter),
            dateLabel = dateLabel,
        )
    }
}
