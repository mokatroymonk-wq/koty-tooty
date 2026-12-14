package com.kotytoty.app.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.kotytoty.app.AppViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** منطق الأعداد والتقدّم وآخر قراءة لكل قسم. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class SectionProgressTest {

    private lateinit var vm: AppViewModel
    private lateinit var store: DhikrStore

    private val morning = DhikrRepository.byId("m_asbahna")!!
    private val evening = DhikrRepository.byId("e_amsayna")!!
    private val sleep = DhikrRepository.byId("s_bismika")!!

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("kotytoty_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        vm = AppViewModel(ApplicationProvider.getApplicationContext())
        store = DhikrStore(context)
    }

    @Test
    fun `add counts inside the right section only`() {
        vm.add(morning, 3)
        vm.add(evening, 2)

        assertEquals(3, vm.sectionToday(DhikrCategory.MORNING))
        assertEquals(2, vm.sectionToday(DhikrCategory.EVENING))
        assertEquals(0, vm.sectionToday(DhikrCategory.SLEEP))
        assertEquals(5, vm.totalToday)
    }

    @Test
    fun `section target is the sum of its dhikr targets`() {
        val expected = DhikrRepository.byCategory(DhikrCategory.MORNING).sumOf { it.target }
        assertEquals(expected, vm.sectionTarget(DhikrCategory.MORNING))

        vm.setTarget(morning, 33)
        val after = expected - morning.target + 33
        assertEquals(after, vm.sectionTarget(DhikrCategory.MORNING))
        // القسم التاني ما اتأثرش.
        assertEquals(
            DhikrRepository.byCategory(DhikrCategory.EVENING).sumOf { it.target },
            vm.sectionTarget(DhikrCategory.EVENING)
        )
    }

    @Test
    fun `changing a target is saved per dhikr in its own section`() {
        vm.setTarget(morning, 7)
        vm.setTarget(sleep, 50)

        val reopened = AppViewModel(ApplicationProvider.getApplicationContext())
        assertEquals(7, reopened.targetOf(morning))
        assertEquals(50, reopened.targetOf(sleep))
        assertEquals(morning.target, reopened.targetOf(evening))
    }

    @Test
    fun `reading marks the section and only that section`() {
        assertEquals(0L, vm.sectionLastRead(DhikrCategory.MORNING))

        vm.add(morning, 1)
        assertTrue(vm.sectionLastRead(DhikrCategory.MORNING) > 0L)
        assertEquals(0L, vm.sectionLastRead(DhikrCategory.EVENING))
        // محفوظ بعد إعادة الفتح.
        assertEquals(
            vm.sectionLastRead(DhikrCategory.MORNING),
            DhikrStore(ApplicationProvider.getApplicationContext()).lastRead(DhikrCategory.MORNING)
        )
    }

    @Test
    fun `taking back a count does not mark the section as read`() {
        vm.add(morning, 2)
        val first = vm.sectionLastRead(DhikrCategory.MORNING)
        vm.add(morning, -1)

        assertEquals(first, vm.sectionLastRead(DhikrCategory.MORNING))
        assertEquals(1, vm.sectionToday(DhikrCategory.MORNING))
    }

    @Test
    fun `reset clears today counts and last read but keeps the grand total`() {
        vm.add(morning, 5)
        vm.add(evening, 4)

        vm.resetToday()

        assertEquals(0, vm.totalToday)
        assertEquals(0, vm.sectionToday(DhikrCategory.MORNING))
        assertEquals(0L, vm.sectionLastRead(DhikrCategory.MORNING))
        assertEquals(0L, vm.sectionLastRead(DhikrCategory.EVENING))
        assertEquals(9, vm.grandTotal())
    }

    @Test
    fun `grand totals are grouped by section`() {
        vm.add(morning, 3)
        vm.add(evening, 2)
        vm.add(sleep, 1)

        val totals = vm.grandTotalsByCategory()
        assertEquals(3, totals[DhikrCategory.MORNING])
        assertEquals(2, totals[DhikrCategory.EVENING])
        assertEquals(1, totals[DhikrCategory.SLEEP])
        assertEquals(0, totals[DhikrCategory.TRAVEL])
        assertEquals(15, totals.size)
    }

    @Test
    fun `store writes last read with the given time`() {
        store.markRead(DhikrCategory.RUQYAH, at = 1_700_000_000_000L)
        assertEquals(1_700_000_000_000L, store.lastRead(DhikrCategory.RUQYAH))
        assertEquals(0L, store.lastRead(DhikrCategory.MARKET))
        assertTrue(store.lastReads().containsKey(DhikrCategory.RUQYAH.id))

        store.clearLastReads()
        assertEquals(0L, store.lastRead(DhikrCategory.RUQYAH))
    }
}
