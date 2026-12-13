package com.kotytoty.app.data

/**
 * تصنيف الذكر. الأذكار اليومية هي المفعلة الآن، والبقية جاهزة للإضافة لاحقًا
 * بمجرد إضافة بياناتها إلى [DhikrRepository].
 */
enum class DhikrCategory(val title: String) {
    DAILY("أذكار اليوم"),
    MORNING("أذكار الصباح"),
    EVENING("أذكار المساء"),
    SLEEP("أذكار النوم"),
    LEAVING_HOME("أذكار الخروج من البيت")
}

/**
 * موديل الذكر الواحد. كل الأذكار في التطبيق عبارة عن بيانات من هذا النوع.
 */
data class Dhikr(
    val id: String,
    val text: String,
    val target: Int,
    val category: DhikrCategory = DhikrCategory.DAILY
)
