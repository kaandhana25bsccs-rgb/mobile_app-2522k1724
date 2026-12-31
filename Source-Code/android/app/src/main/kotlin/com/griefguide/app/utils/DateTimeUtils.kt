package com.griefguide.app.utils

import java.time.Instant
import java.time.LocalDate
import java.time.Year
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

object DateTimeUtils {
    private val dateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault())

    fun formatDate(epochMillis: Long): String {
        return Instant.ofEpochMilli(epochMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .format(dateFormatter)
    }

    /**
     * Returns days remaining until the next occurrence of [dateMillis].
     * Handles leap-year dates (Feb 29 -> Feb 28 in non-leap years) when [repeatAnnually] is true.
     * Returns negative days if [repeatAnnually] is false and the date has already passed.
     */
    fun daysUntilNextOccurrence(
        dateMillis: Long,
        repeatAnnually: Boolean,
        today: LocalDate = LocalDate.now()
    ): Long {
        val originalDate = Instant.ofEpochMilli(dateMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()

        if (!repeatAnnually) {
            return ChronoUnit.DAYS.between(today, originalDate)
        }

        val thisYearDate = safeDateForYear(originalDate, today.year)
        val nextOccurrence = if (!thisYearDate.isBefore(today)) {
            thisYearDate
        } else {
            safeDateForYear(originalDate, today.year + 1)
        }
        return ChronoUnit.DAYS.between(today, nextOccurrence)
    }

    private fun safeDateForYear(date: LocalDate, year: Int): LocalDate {
        val day = if (date.monthValue == 2 && date.dayOfMonth == 29 && !Year.isLeap(year.toLong())) {
            28
        } else {
            date.dayOfMonth
        }
        return LocalDate.of(year, date.monthValue, day)
    }
}
