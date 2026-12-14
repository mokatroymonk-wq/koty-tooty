package com.kotytoty.app.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.kotytoty.app.notifications.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class DhikrStoreTest {

    private lateinit var store: DhikrStore
    private val day = "2026-01-15"
    private val yesterday = "2026-01-14"
    private val salawat = DhikrRepository.byId("salawat")!!
    private val subhan = DhikrRepository.byId("subhanallah")!!

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("kotytoty_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        store = DhikrStore(context)
    }

    @Test
    fun `add increases the count and never goes below zero`() {
        assertEquals(1, store.add(salawat, day, 1))
        assertEquals(2, store.add(salawat, day, 1))
        assertEquals(1, store.add(salawat, day, -1))
        assertEquals(0, store.add(salawat, day, -5))
        assertEquals(0, store.count(day, salawat.id))
    }

    @Test
    fun `counts are tracked per day and totals are kept`() {
        store.add(salawat, day, 3)
        store.add(subhan, day, 2)
        store.add(salawat, yesterday, 4)

        assertEquals(5, store.dayTotal(day))
        assertEquals(4, store.dayTotal(yesterday))
        // الإجمالي التراكمي يشمل كل الأيام.
        assertEquals(7, store.grandTotals(DhikrRepository.all)[salawat.id])
        assertEquals(2, store.grandTotals(DhikrRepository.all)[subhan.id])
        assertEquals(9, store.grandTotal())
        assertEquals(setOf(day, yesterday), store.activeDays(day, lookback = 30))
    }

    @Test
    fun `reset clears today only`() {
        store.add(salawat, day, 6)
        store.add(salawat, yesterday, 4)

        store.resetDay(day, DhikrRepository.all)

        assertEquals(0, store.count(day, salawat.id))
        assertEquals(0, store.dayTotal(day))
        assertEquals(4, store.dayTotal(yesterday))
        // الإجمالي التراكمي يبقى كما هو.
        assertEquals(10, store.grandTotal())
    }

    @Test
    fun `target defaults to one hundred and saves changes`() {
        assertEquals(100, store.target(salawat))

        store.setTarget(salawat, 33)
        assertEquals(33, store.target(salawat))
        // الهدف الجديد يبقى محفوظ بعد إعادة فتح التخزين.
        val reopened = DhikrStore(ApplicationProvider.getApplicationContext<Context>())
        assertEquals(33, reopened.target(salawat))
        // كل الأذكار التانية فضلت على هدفها الافتراضي.
        assertEquals(DhikrRepository.totalTarget() - salawat.target + 33, store.totalTarget(DhikrRepository.all))
    }

    @Test
    fun `lowering the target keeps the saved counter`() {
        store.add(salawat, day, 37)
        store.setTarget(salawat, 33)

        assertEquals(37, store.count(day, salawat.id))
        assertEquals(37, store.dayTotal(day))
    }

    @Test
    fun `target is clamped between one and ten thousand`() {
        store.setTarget(salawat, 0)
        assertEquals(1, store.target(salawat))

        store.setTarget(salawat, 50_000)
        assertEquals(10_000, store.target(salawat))
    }

    @Test
    fun `settings have sane defaults`() {
        assertTrue(store.hapticsEnabled)
        assertEquals(false, store.reminderEnabled)
        assertEquals(21, store.reminderHour)
        assertEquals(0, store.reminderMinute)
    }

    @Test
    fun `reminder delay points to the next chosen time within a day`() {
        val delay = ReminderScheduler.delayUntil(21, 0)
        assertTrue(delay > 0)
        assertTrue(delay <= TimeUnit.DAYS.toMillis(1))

        val arrival = Calendar.getInstance().apply { timeInMillis = timeInMillis + delay }
        assertEquals(21, arrival.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, arrival.get(Calendar.MINUTE))
    }
}
