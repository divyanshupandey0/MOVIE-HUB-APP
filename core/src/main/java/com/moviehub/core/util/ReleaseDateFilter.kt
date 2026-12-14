package com.moviehub.core.util

import java.time.LocalDate
import java.time.format.DateTimeParseException

/**
 * Strict release-date validation for movies and TV series.
 * Excludes items with missing, invalid, or future release/first_air dates.
 */
object ReleaseDateFilter {

    fun parseDateOrNull(dateStr: String?): LocalDate? {
        val trimmed = dateStr?.trim().orEmpty()
        if (trimmed.length < 10) return null
        return try {
            LocalDate.parse(trimmed.substring(0, 10))
        } catch (_: DateTimeParseException) {
            null
        }
    }

    fun isReleased(dateStr: String?, today: LocalDate = LocalDate.now()): Boolean {
        val date = parseDateOrNull(dateStr) ?: return false
        return !date.isAfter(today)
    }

    fun isWithinLastDays(dateStr: String?, days: Long = 90L, today: LocalDate = LocalDate.now()): Boolean {
        val date = parseDateOrNull(dateStr) ?: return false
        val cutoff = today.minusDays(days)
        return !date.isAfter(today) && !date.isBefore(cutoff)
    }
}
