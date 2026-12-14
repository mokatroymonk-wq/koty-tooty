package com.kotytoty.app.data

/**
 * أقسام الأذكار. كل قسم شاشة لوحده، وله معرّف ثابت يُستخدم في مفاتيح التخزين،
 * فلو تغيّر الاسم المعروض ما تتأثرش أرقام المستخدم المحفوظة.
 */
enum class DhikrCategory(
    val id: String,
    val title: String,
    val emoji: String,
    val subtitle: String
) {
    MORNING("morning", "أذكار الصباح", "🌅", "من الفجر لحد الضحى"),
    EVENING("evening", "أذكار المساء", "🌇", "من العصر لحد المغرب"),
    SLEEP("sleep", "أذكار النوم", "🌙", "قبل النوم وعند الاستيقاظ"),
    HOME("home", "الخروج من المنزل والدخول إليه", "🚪", "قبل ما تخرج ولما ترجع"),
    PRAYER("prayer", "أذكار بعد الصلاة", "🕌", "بعد كل صلاة مفروضة"),
    WUDU("wudu", "أذكار الوضوء", "💧", "بعد ما تخلص وضوء"),
    TRAVEL("travel", "أذكار السفر", "✈️", "الركوب والطريق والنزول"),
    MOSQUE("mosque", "دخول المسجد والخروج منه", "🕌", "عند الباب"),
    FOOD("food", "أذكار الطعام والشراب", "🍽️", "قبل الأكل وبعده"),
    DISTRESS("distress", "أذكار الكرب والهم", "🤲", "لما يضيق صدرك"),
    RUQYAH("ruqyah", "الرقية الشرعية", "🛡️", "قرآن وأدعية للشفاء"),
    TOILET("toilet", "أذكار دخول الخلاء", "🚻", "دخول وخروج"),
    RAIN("rain", "أذكار المطر", "🌧️", "لما ينزل المطر"),
    MARKET("market", "أذكار السوق", "🛒", "عند دخول السوق"),
    DAILY("daily", "الأذكار اليومية", "📿", "الورد الأساسي اليومي");

    companion object {
        fun byId(id: String): DhikrCategory? = entries.firstOrNull { it.id == id }
    }
}

/**
 * موديل الذكر الواحد. كل الأذكار في التطبيق بيانات من هذا النوع.
 *
 * [target] هو عدد التكرار كما ورد في السنة، وهو الافتراضي اللي يبدأ بيه المستخدم
 * ويقدر يغيّره بعدين. [source] نص قصير تحت الذكر: رقم الحديث أو «من حصن المسلم».
 */
data class Dhikr(
    val id: String,
    val text: String,
    val target: Int,
    val source: String,
    val category: DhikrCategory
)
