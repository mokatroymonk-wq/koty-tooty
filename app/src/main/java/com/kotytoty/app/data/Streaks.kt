package com.kotytoty.app.data

/** حسابات السلسلة، منفصلة عن أندرويد لتُختبر بسهولة. */
object Streaks {

    /**
     * عدد الأيام المتتالية التي فيها ذكر واحد على الأقل.
     * إذا لم يبدأ اليوم بعد، تُحسب السلسلة من أمس حتى لا تضيع قبل نهاية اليوم.
     */
    fun currentStreak(activeDays: Set<String>, today: String): Int {
        var cursor = if (activeDays.contains(today)) today else DayKey.shift(today, -1)
        var streak = 0
        var guard = 0
        while (activeDays.contains(cursor) && guard < 5000) {
            streak += 1
            cursor = DayKey.shift(cursor, -1)
            guard += 1
        }
        return streak
    }
}
