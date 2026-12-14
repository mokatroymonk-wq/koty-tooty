package com.kotytoty.app.data

import android.content.Context
import android.content.SharedPreferences

/**
 * تخزين بسيط ومحلي بالكامل عبر SharedPreferences (بدون إنترنت وبدون حساب).
 *
 * المفاتيح:
 *  c|اليوم|معرف = عدّاد ذكر في يوم
 *  t|اليوم     = مجموع اليوم
 *  g|معرف      = الإجمالي التراكمي للذكر
 *  target|معرف = العدد اللي المستخدم حدده للذكر
 *  lr|قسم      = وقت آخر قراءة في قسم
 */
class DhikrStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("kotytoty_prefs", Context.MODE_PRIVATE)

    fun counts(day: String, dhikrs: List<Dhikr>): Map<String, Int> =
        dhikrs.associate { it.id to prefs.getInt(countKey(day, it.id), 0) }

    fun count(day: String, id: String): Int = prefs.getInt(countKey(day, id), 0)

    fun add(dhikr: Dhikr, day: String, delta: Int): Int {
        val current = prefs.getInt(countKey(day, dhikr.id), 0)
        val next = (current + delta).coerceAtLeast(0)
        val applied = next - current
        if (applied == 0) return current
        prefs.edit()
            .putInt(countKey(day, dhikr.id), next)
            .putInt(dayTotalKey(day), prefs.getInt(dayTotalKey(day), 0) + applied)
            .putInt(grandKey(dhikr.id), prefs.getInt(grandKey(dhikr.id), 0) + applied)
            .apply()
        return next
    }

    fun dayTotal(day: String): Int = prefs.getInt(dayTotalKey(day), 0)

    fun dayTotals(days: List<String>): Map<String, Int> =
        days.associateWith { dayTotal(it) }

    fun grandTotals(dhikrs: List<Dhikr>): Map<String, Int> =
        dhikrs.associate { it.id to prefs.getInt(grandKey(it.id), 0) }

    fun grandTotal(): Int = DhikrRepository.all.sumOf { prefs.getInt(grandKey(it.id), 0) }

    /** العدد اللي المستخدم حدده للذكر. الافتراضي هو العدد اللي في القائمة. */
    fun target(dhikr: Dhikr): Int =
        prefs.getInt(targetKey(dhikr.id), dhikr.target).coerceIn(MIN_TARGET, MAX_TARGET)

    fun setTarget(dhikr: Dhikr, value: Int) {
        prefs.edit()
            .putInt(targetKey(dhikr.id), value.coerceIn(MIN_TARGET, MAX_TARGET))
            .apply()
    }

    fun totalTarget(dhikrs: List<Dhikr>): Int = dhikrs.sumOf { target(it) }

    /** وقت آخر زيادة في عدّاد أي ذكر في القسم (ميلي ثانية)، أو صفر لو لسه ما اتقراش. */
    fun lastRead(category: DhikrCategory): Long = prefs.getLong(lastReadKey(category.id), 0L)

    fun lastReads(): Map<String, Long> =
        DhikrCategory.entries.associate { it.id to prefs.getLong(lastReadKey(it.id), 0L) }

    fun markRead(category: DhikrCategory, at: Long = System.currentTimeMillis()) {
        prefs.edit().putLong(lastReadKey(category.id), at).apply()
    }

    fun clearLastReads() {
        val editor = prefs.edit()
        for (category in DhikrCategory.entries) editor.remove(lastReadKey(category.id))
        editor.apply()
    }

    /** الأيام التي فيها تقدّم، بحثًا في آخر [lookback] يوم. */
    fun activeDays(today: String, lookback: Int = 400): Set<String> =
        DayKey.lastDays(lookback, today).filter { dayTotal(it) > 0 }.toSet()

    /** تصفير أرقام اليوم فقط. الإجماليات التراكمية تبقى محفوظة. */
    fun resetDay(day: String, dhikrs: List<Dhikr>) {
        val editor = prefs.edit()
        for (dhikr in dhikrs) {
            editor.putInt(countKey(day, dhikr.id), 0)
        }
        editor.putInt(dayTotalKey(day), 0)
        editor.apply()
    }

    var hapticsEnabled: Boolean
        get() = prefs.getBoolean(KEY_HAPTICS, true)
        set(value) = prefs.edit().putBoolean(KEY_HAPTICS, value).apply()

    var reminderEnabled: Boolean
        get() = prefs.getBoolean(KEY_REMINDER_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_REMINDER_ENABLED, value).apply()

    var reminderHour: Int
        get() = prefs.getInt(KEY_REMINDER_HOUR, 21)
        set(value) = prefs.edit().putInt(KEY_REMINDER_HOUR, value).apply()

    var reminderMinute: Int
        get() = prefs.getInt(KEY_REMINDER_MINUTE, 0)
        set(value) = prefs.edit().putInt(KEY_REMINDER_MINUTE, value).apply()

    /** وقت آخر فحص تحديث (ميلي ثانية). */
    var lastUpdateCheck: Long
        get() = prefs.getLong(KEY_LAST_UPDATE_CHECK, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_UPDATE_CHECK, value).apply()

    private fun countKey(day: String, id: String) = "c|$day|$id"
    private fun dayTotalKey(day: String) = "t|$day"
    private fun grandKey(id: String) = "g|$id"
    private fun targetKey(id: String) = "target|$id"
    private fun lastReadKey(categoryId: String) = "lr|$categoryId"

    companion object {
        const val MIN_TARGET = 1
        const val MAX_TARGET = 10_000

        private const val KEY_HAPTICS = "settings.haptics"
        private const val KEY_REMINDER_ENABLED = "settings.reminder.enabled"
        private const val KEY_REMINDER_HOUR = "settings.reminder.hour"
        private const val KEY_REMINDER_MINUTE = "settings.reminder.minute"
        private const val KEY_LAST_UPDATE_CHECK = "updates.lastCheck"
    }
}
