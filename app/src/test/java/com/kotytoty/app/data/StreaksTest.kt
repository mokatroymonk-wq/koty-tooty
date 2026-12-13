package com.kotytoty.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class StreaksTest {

    private val today = "2026-01-15"

    @Test
    fun `streak includes today and consecutive earlier days`() {
        val active = setOf("2026-01-15", "2026-01-14", "2026-01-13")
        assertEquals(3, Streaks.currentStreak(active, today))
    }

    @Test
    fun `streak keeps counting from yesterday when today is empty`() {
        val active = setOf("2026-01-14", "2026-01-13")
        assertEquals(2, Streaks.currentStreak(active, today))
    }

    @Test
    fun `gap stops the streak`() {
        val active = setOf("2026-01-15", "2026-01-14", "2026-01-12")
        assertEquals(2, Streaks.currentStreak(active, today))
    }

    @Test
    fun `no activity gives zero`() {
        assertEquals(0, Streaks.currentStreak(emptySet(), today))
    }
}
