package com.kotytoty.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DhikrRepositoryTest {

    @Test
    fun `daily dhikr are the same five with target 100`() {
        val daily = DhikrRepository.byCategory(DhikrCategory.DAILY)
        assertEquals(5, daily.size)
        assertEquals(listOf("salawat", "subhanallah", "alhamdulillah", "allahuakbar", "istighfar"), daily.map { it.id })
        assertTrue(daily.all { it.target == 100 })
    }

    @Test
    fun `the five old texts are unchanged`() {
        val texts = DhikrRepository.byCategory(DhikrCategory.DAILY).map { it.text }
        assertEquals(
            listOf(
                "اللهم صلِّ على محمد ﷺ",
                "سبحان الله",
                "الحمد لله",
                "الله أكبر",
                "أستغفر الله العظيم"
            ),
            texts
        )
    }

    @Test
    fun `every section has dhikr`() {
        assertEquals(15, DhikrRepository.sections.size)
        for (category in DhikrRepository.sections) {
            assertTrue(category.title.isNotBlank())
            assertTrue(category.emoji.isNotBlank())
            assertTrue("${category.id} فاضي", DhikrRepository.countIn(category) > 0)
        }
    }

    @Test
    fun `the requested sections are all there`() {
        val titles = DhikrRepository.sections.map { it.title }
        listOf(
            "أذكار الصباح",
            "أذكار المساء",
            "أذكار النوم",
            "الخروج من المنزل والدخول إليه",
            "أذكار بعد الصلاة",
            "أذكار الوضوء",
            "أذكار السفر",
            "دخول المسجد والخروج منه",
            "أذكار الطعام والشراب",
            "أذكار الكرب والهم",
            "الرقية الشرعية",
            "الأذكار اليومية"
        ).forEach { assertTrue("ناقص: $it", titles.contains(it)) }
    }

    @Test
    fun `ids are unique`() {
        val ids = DhikrRepository.all.map { it.id }
        assertEquals(ids.size, ids.distinct().size)
    }

    @Test
    fun `every dhikr has a source and a sane target`() {
        for (dhikr in DhikrRepository.all) {
            assertTrue("${dhikr.id} من غير مصدر", dhikr.source.isNotBlank())
            assertTrue("${dhikr.id} عدد غريب", dhikr.target in DhikrStore.MIN_TARGET..DhikrStore.MAX_TARGET)
            assertTrue("${dhikr.id} نص فاضي", dhikr.text.isNotBlank())
        }
    }

    @Test
    fun `totals match the sum of every dhikr target`() {
        assertEquals(DhikrRepository.all.sumOf { it.target }, DhikrRepository.totalTarget())
        assertEquals(DhikrRepository.all.size, DhikrRepository.sections.sumOf { DhikrRepository.countIn(it) })
    }

    @Test
    fun `sections are looked up by stable id`() {
        assertEquals(DhikrCategory.MORNING, DhikrCategory.byId("morning"))
        assertEquals(null, DhikrCategory.byId("غير موجود"))
    }
}
