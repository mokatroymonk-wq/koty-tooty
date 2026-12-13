package com.kotytoty.app.data

/**
 * القائمة الوحيدة لكل الأذكار. لإضافة أذكار الصباح والمساء والنوم والخروج من البيت
 * لاحقًا: أضف عناصر جديدة هنا بنفس الموديل، وستظهر تلقائيًا عبر [byCategory].
 */
object DhikrRepository {

    val all: List<Dhikr> = listOf(
        Dhikr(id = "salawat", text = "اللهم صلِّ على محمد ﷺ", target = 100, category = DhikrCategory.DAILY),
        Dhikr(id = "subhanallah", text = "سبحان الله", target = 100, category = DhikrCategory.DAILY),
        Dhikr(id = "alhamdulillah", text = "الحمد لله", target = 100, category = DhikrCategory.DAILY),
        Dhikr(id = "allahuakbar", text = "الله أكبر", target = 100, category = DhikrCategory.DAILY),
        Dhikr(id = "istighfar", text = "أستغفر الله العظيم", target = 100, category = DhikrCategory.DAILY)
    )

    fun byCategory(category: DhikrCategory): List<Dhikr> = all.filter { it.category == category }

    val categories: List<DhikrCategory>
        get() = all.map { it.category }.distinct()

    fun totalTarget(): Int = all.sumOf { it.target }

    fun byId(id: String): Dhikr? = all.firstOrNull { it.id == id }
}
