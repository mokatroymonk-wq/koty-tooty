package com.kotytoty.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class LastReadLabelTest {

    private val now = Calendar.getInstance().apply {
        set(2026, Calendar.MARCH, 10, 20, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private fun daysAgo(days: Int): Long = Calendar.getInstance().apply {
        timeInMillis = now
        add(Calendar.DAY_OF_YEAR, -days)
    }.timeInMillis

    @Test
    fun `never read shows the empty label`() {
        assertEquals(LastReadLabel.NEVER, LastReadLabel.of(0L, now))
        assertEquals(LastReadLabel.NEVER, LastReadLabel.of(-5L, now))
    }

    @Test
    fun `today and yesterday have their own words`() {
        assertEquals("آخر قراءة: النهاردة", LastReadLabel.of(now, now))
        assertEquals("آخر قراءة: امبارح", LastReadLabel.of(daysAgo(1), now))
    }

    @Test
    fun `older reads count the days`() {
        assertEquals("آخر قراءة: من ٣ يوم", LastReadLabel.of(daysAgo(3), now))
        assertEquals("آخر قراءة: من فترة", LastReadLabel.of(daysAgo(60), now))
    }

    @Test
    fun `minutes inside the same day are not days`() {
        assertEquals(0, LastReadLabel.daysBetween(now - 60_000L, now))
        assertEquals(2, LastReadLabel.daysBetween(daysAgo(2), now))
    }
}
