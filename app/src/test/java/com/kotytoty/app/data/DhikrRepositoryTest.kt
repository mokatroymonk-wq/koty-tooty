package com.kotytoty.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DhikrRepositoryTest {

    @Test
    fun `contains the five daily dhikr with target 100`() {
        assertEquals(5, DhikrRepository.byCategory(DhikrCategory.DAILY).size)
        assertTrue(DhikrRepository.all.all { it.target == 100 })
        assertEquals(500, DhikrRepository.totalTarget())
    }

    @Test
    fun `ids are unique`() {
        val ids = DhikrRepository.all.map { it.id }
        assertEquals(ids.size, ids.distinct().size)
    }

    @Test
    fun `expected texts are present`() {
        val texts = DhikrRepository.all.map { it.text }
        assertTrue(texts.contains("اللهم صلِّ على محمد ﷺ"))
        assertTrue(texts.contains("سبحان الله"))
        assertTrue(texts.contains("الحمد لله"))
        assertTrue(texts.contains("الله أكبر"))
        assertTrue(texts.contains("أستغفر الله العظيم"))
    }

    @Test
    fun `new categories are ready in the model`() {
        val categories = DhikrCategory.entries.map { it.title }
        assertTrue(categories.contains("أذكار الصباح"))
        assertTrue(categories.contains("أذكار المساء"))
        assertTrue(categories.contains("أذكار النوم"))
        assertTrue(categories.contains("أذكار الخروج من البيت"))
        assertTrue(DhikrRepository.byCategory(DhikrCategory.MORNING).isEmpty())
    }
}
