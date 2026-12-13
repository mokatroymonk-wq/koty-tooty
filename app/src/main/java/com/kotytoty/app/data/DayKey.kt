package com.kotytoty.app.data

import java.util.Calendar
import java.util.Locale

/**
 * مفاتيح الأيام بصيغة yyyy-MM-dd بالتوقيت المحلي للموبايل.
 * الاعتماد على التاريخ في المفتاح يجعل العدّاد يتصفّر تلقائيًا عند منتصف الليل.
 */
object DayKey {

    fun today(): String = format(Calendar.getInstance())

    fun format(calendar: Calendar): String = String.format(
        Locale.US,
        "%04d-%02d-%02d",
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH) + 1,
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    fun shift(key: String, days: Int): String {
        val parts = key.split("-")
        val calendar = Calendar.getInstance().apply {
            clear()
            set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
            add(Calendar.DAY_OF_YEAR, days)
        }
        return format(calendar)
    }

    /** الميلي ثانية المتبقية حتى منتصف الليل المحلي. */
    fun millisUntilMidnight(): Long {
        val now = Calendar.getInstance()
        val midnight = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 1)
            set(Calendar.MILLISECOND, 0)
        }
        return (midnight.timeInMillis - now.timeInMillis).coerceAtLeast(1_000L)
    }

    /** قائمة أيام متتالية تنتهي بـ [endKey]، الأقدم أولًا. */
    fun lastDays(count: Int, endKey: String): List<String> {
        if (count <= 0) return emptyList()
        return (count - 1 downTo 0).map { shift(endKey, -it) }
    }
}
