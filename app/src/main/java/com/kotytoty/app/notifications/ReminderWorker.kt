package com.kotytoty.app.notifications

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.kotytoty.app.data.DhikrRepository
import com.kotytoty.app.data.DhikrStore
import com.kotytoty.app.data.DayKey
import com.kotytoty.app.ui.ArabicNumbers

/** يعمل أوفلاين بالكامل: يقرأ الأرقام من التخزين المحلي ويرسل تذكيرًا واحدًا. */
class ReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        val store = DhikrStore(applicationContext)
        if (!store.reminderEnabled) return Result.success()

        val day = DayKey.today()
        val counts = store.counts(day, DhikrRepository.all)
        val remaining = (store.totalTarget(DhikrRepository.all) - counts.values.sum()).coerceAtLeast(0)

        val text = if (remaining > 0) {
            "فاضل لك ${ArabicNumbers.of(remaining)} ذكر النهاردة — اخلصهم قبل ما اليوم يخلص"
        } else {
            "كملت أذكار النهاردة كلها، تقبل الله منك 🤍"
        }

        ReminderNotifications.show(applicationContext, text)
        return Result.success()
    }
}
