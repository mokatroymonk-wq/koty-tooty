package com.kotytoty.app.ui

import android.icu.util.IslamicCalendar
import android.icu.util.TimeZone
import android.icu.util.ULocale
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** التاريخ الهجري (أم القرى) والميلادي بالعربي. */
object Dates {

    private val hijriMonths = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
        "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    fun hijri(date: Date = Date()): String {
        return try {
            val calendar = IslamicCalendar(TimeZone.getDefault(), ULocale("ar")).apply {
                calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
                time = date
            }
            val day = calendar.get(Calendar.DAY_OF_MONTH)
            val month = hijriMonths[calendar.get(Calendar.MONTH).coerceIn(0, 11)]
            val year = calendar.get(Calendar.YEAR)
            "${ArabicNumbers.of(day)} $month ${ArabicNumbers.of(year)} هـ"
        } catch (exception: Exception) {
            ""
        }
    }

    fun gregorian(date: Date = Date()): String {
        val format = SimpleDateFormat("d MMMM yyyy", Locale("ar"))
        return ArabicNumbers.of(format.format(date)) + " م"
    }

    fun clock(hour: Int, minute: Int): String {
        val hour12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        val suffix = if (hour < 12) "ص" else "م"
        val minuteText = if (minute < 10) "0$minute" else "$minute"
        return "${ArabicNumbers.of(hour12)}:${ArabicNumbers.of(minuteText)} $suffix"
    }

    fun now(): Date = Calendar.getInstance().time
}
