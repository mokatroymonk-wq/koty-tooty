package com.kotytoty.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class DayKeyTest {

    @Test
    fun `shift moves across month and year`() {
        assertEquals("2025-01-01", DayKey.shift("2024-12-31", 1))
        assertEquals("2024-12-31", DayKey.shift("2025-01-01", -1))
        assertEquals("2024-02-29", DayKey.shift("2024-03-01", -1))
        assertEquals("2025-03-01", DayKey.shift("2025-02-28", 1))
    }

    @Test
    fun `lastDays returns ordered consecutive days ending at endKey`() {
        val days = DayKey.lastDays(30, "2026-01-15")
        assertEquals(30, days.size)
        assertEquals("2025-12-17", days.first())
        assertEquals("2026-01-15", days.last())
        assertEquals(30, days.distinct().size)
    }

    @Test
    fun `lastDays of zero is empty`() {
        assertEquals(emptyList<String>(), DayKey.lastDays(0, "2026-01-15"))
    }
}
