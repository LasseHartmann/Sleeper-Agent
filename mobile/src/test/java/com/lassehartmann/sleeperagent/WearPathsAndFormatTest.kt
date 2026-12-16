package com.lassehartmann.sleeperagent

import com.lassehartmann.sleeperagent.ui.TriggerTimeFormatter
import com.lassehartmann.sleeperagent.wear.WearPaths
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneOffset
import java.time.ZonedDateTime

class WearPathsAndFormatTest {

    @Test
    fun parsesTestAndSleepPayloads() {
        assertEquals(WearPaths.SOURCE_TEST, WearPaths.parseTriggerSource("test".encodeToByteArray()))
        assertEquals(WearPaths.SOURCE_TEST, WearPaths.parseTriggerSource(" TEST ".encodeToByteArray()))
        assertEquals(WearPaths.SOURCE_SLEEP, WearPaths.parseTriggerSource("sleep".encodeToByteArray()))
        assertEquals(WearPaths.SOURCE_SLEEP, WearPaths.parseTriggerSource(ByteArray(0)))
        assertEquals(WearPaths.SOURCE_SLEEP, WearPaths.parseTriggerSource("unknown".encodeToByteArray()))
    }

    @Test
    fun formatsTodayYesterdayAndOlderDates() {
        val zone = ZoneOffset.UTC
        val now = ZonedDateTime.of(2026, 12, 16, 15, 30, 0, 0, zone).toInstant().toEpochMilli()

        val earlierToday = ZonedDateTime.of(2026, 12, 16, 1, 5, 0, 0, zone).toInstant().toEpochMilli()
        val formattedToday = TriggerTimeFormatter.format(earlierToday, nowMillis = now, zoneId = zone)
        assertEquals("01:05", formattedToday.timeText)
        assertEquals("TODAY", formattedToday.dateLabel)

        val yesterday = ZonedDateTime.of(2026, 12, 15, 23, 42, 0, 0, zone).toInstant().toEpochMilli()
        val formattedYesterday = TriggerTimeFormatter.format(yesterday, nowMillis = now, zoneId = zone)
        assertEquals("23:42", formattedYesterday.timeText)
        assertEquals("YESTERDAY", formattedYesterday.dateLabel)

        val older = ZonedDateTime.of(2026, 12, 10, 22, 15, 0, 0, zone).toInstant().toEpochMilli()
        val formattedOlder = TriggerTimeFormatter.format(older, nowMillis = now, zoneId = zone)
        assertEquals("22:15", formattedOlder.timeText)
        assertEquals("DEC 10", formattedOlder.dateLabel)
    }
}
