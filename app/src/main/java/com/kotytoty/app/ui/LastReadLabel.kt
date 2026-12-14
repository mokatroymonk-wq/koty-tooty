package com.kotytoty.app.ui

import java.util.Calendar

/**
 * نص «آخر مرة اتقرأ» لكل قسم، من وقت آخر زيادة في عدّاد أي ذكر في القسم.
 */
object LastReadLabel {

    const val NEVER = "لسه ما اتقراش"

    fun of(lastRead: Long, now: Long = System.currentTimeMillis()): String {
        if (lastRead <= 0L) return NEVER
        val days = daysBetween(lastRead, now)
        return when {
            days <= 0 -> "آخر قراءة: النهاردة"
            days == 1 -> "آخر قراءة: امبارح"
            days < 30 -> "آخر قراءة: من ${ArabicNumbers.of(days)} يوم"
            else -> "آخر قراءة: من فترة"
        }
    }

    /** فرق الأيام بين اللحظتين، من غير النظر للساعة. */
    fun daysBetween(from: Long, to: Long): Int {
        val start = startOfDay(from)
        val end = startOfDay(to)
        return ((end - start) / 86_400_000L).toInt()
    }

    private fun startOfDay(millis: Long): Long = Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}
