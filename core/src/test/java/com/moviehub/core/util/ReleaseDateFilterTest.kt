package com.moviehub.core.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ReleaseDateFilterTest {

    private val today = LocalDate.of(2026, 12, 14)

    @Test
    fun `past released movie is included`() {
        assertTrue(ReleaseDateFilter.isReleased("2026-10-01", today))
    }

    @Test
    fun `movie releasing next month is excluded`() {
        assertFalse(ReleaseDateFilter.isReleased("2027-01-15", today))
    }

    @Test
    fun `movie releasing next year is excluded`() {
        assertFalse(ReleaseDateFilter.isReleased("2027-08-20", today))
    }

    @Test
    fun `already aired TV series with upcoming episodes remains visible`() {
        assertTrue(ReleaseDateFilter.isReleased("2024-03-10", today))
    }

    @Test
    fun `TV series whose first episode has not aired is excluded`() {
        assertFalse(ReleaseDateFilter.isReleased("2027-02-01", today))
    }

    @Test
    fun `recent global releases within 90 days are included`() {
        assertTrue(ReleaseDateFilter.isWithinLastDays("2026-11-20", 90, today)) // Indian/Korean/Japanese/US
        assertTrue(ReleaseDateFilter.isWithinLastDays("2026-09-15", 90, today)) // boundary 90 days
        assertFalse(ReleaseDateFilter.isWithinLastDays("2026-09-14", 90, today)) // 91 days ago
    }

    @Test
    fun `missing or invalid release date is excluded`() {
        assertFalse(ReleaseDateFilter.isReleased(null, today))
        assertFalse(ReleaseDateFilter.isReleased("", today))
        assertFalse(ReleaseDateFilter.isReleased("invalid-date", today))
    }
}
