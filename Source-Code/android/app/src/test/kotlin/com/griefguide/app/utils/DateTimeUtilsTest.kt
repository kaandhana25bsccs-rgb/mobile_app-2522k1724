package com.griefguide.app.utils

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class DateTimeUtilsTest {

    private fun millisFor(year: Int, month: Int, day: Int): Long {
        return LocalDate.of(year, month, day)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    @Test
    fun `daysUntilNextOccurrence returns 0 for today`() {
        val today = LocalDate.of(2026, 6, 15)
        val millis = millisFor(2020, 6, 15)
        assertEquals(0L, DateTimeUtils.daysUntilNextOccurrence(millis, repeatAnnually = true, today = today))
    }

    @Test
    fun `daysUntilNextOccurrence handles leap year Feb 29 in non-leap year`() {
        val today = LocalDate.of(2026, 2, 20)
        val leapMillis = millisFor(2020, 2, 29)
        assertEquals(8L, DateTimeUtils.daysUntilNextOccurrence(leapMillis, repeatAnnually = true, today = today))
    }

    @Test
    fun `daysUntilNextOccurrence returns negative for past non-repeating date`() {
        val today = LocalDate.of(2026, 6, 15)
        val pastMillis = millisFor(2026, 6, 10)
        assertEquals(-5L, DateTimeUtils.daysUntilNextOccurrence(pastMillis, repeatAnnually = false, today = today))
    }
}
