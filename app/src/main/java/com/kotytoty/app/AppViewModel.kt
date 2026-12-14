package com.kotytoty.app

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kotytoty.app.data.Dhikr
import com.kotytoty.app.data.DhikrCategory
import com.kotytoty.app.data.DhikrRepository
import com.kotytoty.app.data.DhikrStore
import com.kotytoty.app.data.DayKey
import com.kotytoty.app.data.Streaks
import com.kotytoty.app.notifications.ReminderScheduler
import com.kotytoty.app.ui.Dates
import com.kotytoty.app.updates.ApkUpdater
import com.kotytoty.app.updates.UpdateChecker
import com.kotytoty.app.updates.UpdateInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Date

/** حالة فحص/تنزيل التحديث. */
sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data object Checking : UpdateUiState
    data object UpToDate : UpdateUiState
    data class Available(val info: UpdateInfo) : UpdateUiState
    data class Downloading(val info: UpdateInfo, val percent: Int) : UpdateUiState
    data class Ready(val info: UpdateInfo) : UpdateUiState
    data class Failed(val message: String) : UpdateUiState
}

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val store = DhikrStore(application)

    var day by mutableStateOf(DayKey.today())
        private set

    var counts by mutableStateOf(store.counts(day, DhikrRepository.all))
        private set

    /** أهداف الأذكار اللي حددها المستخدم. الافتراضي ١٠٠. */
    var targets by mutableStateOf(DhikrRepository.all.associate { it.id to store.target(it) })
        private set

    /** وقت آخر قراءة لكل قسم: معرّف القسم ← ميلي ثانية. */
    var lastReads by mutableStateOf(store.lastReads())
        private set

    var hapticsEnabled by mutableStateOf(store.hapticsEnabled)
        private set

    var reminderEnabled by mutableStateOf(store.reminderEnabled)
        private set

    var reminderHour by mutableStateOf(store.reminderHour)
        private set

    var reminderMinute by mutableStateOf(store.reminderMinute)
        private set

    /** تاريخ عرض التاريخ الهجري/الميلادي، يتحدث مع تغيّر اليوم. */
    var dateStamp by mutableStateOf(Date())
        private set

    var updateState by mutableStateOf<UpdateUiState>(UpdateUiState.Idle)
        private set

    private var downloadedApk: File? = null

    val totalTarget: Int
        get() = DhikrRepository.all.sumOf { targets[it.id] ?: it.target }

    val totalToday: Int
        get() = DhikrRepository.all.sumOf { counts[it.id] ?: 0 }

    val hijriDate: String
        get() = Dates.hijri(dateStamp)

    val gregorianDate: String
        get() = Dates.gregorian(dateStamp)

    val versionName: String = BuildConfig.VERSION_NAME

    /** يستدعيها كل فترة وعند العودة للتطبيق، فتُصفّر الأرقام عند منتصف الليل. */
    fun refreshDay() {
        val today = DayKey.today()
        if (today != day) {
            day = today
            dateStamp = Date()
            counts = store.counts(today, DhikrRepository.all)
        }
    }

    fun add(dhikr: Dhikr, delta: Int) {
        refreshDay()
        val before = counts[dhikr.id] ?: 0
        val after = store.add(dhikr, day, delta)
        counts = store.counts(day, DhikrRepository.all)
        // أي زيادة في القسم بتسجل وقت آخر قراءة ليه.
        if (after > before) {
            store.markRead(dhikr.category)
            lastReads = store.lastReads()
        }
    }

    fun resetToday() {
        refreshDay()
        store.resetDay(day, DhikrRepository.all)
        store.clearLastReads()
        counts = store.counts(day, DhikrRepository.all)
        lastReads = store.lastReads()
    }

    // ---------- الأقسام ----------

    fun sectionToday(category: DhikrCategory): Int =
        DhikrRepository.byCategory(category).sumOf { counts[it.id] ?: 0 }

    fun sectionTarget(category: DhikrCategory): Int =
        DhikrRepository.byCategory(category).sumOf { targets[it.id] ?: it.target }

    fun sectionLastRead(category: DhikrCategory): Long = lastReads[category.id] ?: 0L

    /** الإجمالي التراكمي لكل قسم من بداية استخدام التطبيق. */
    fun grandTotalsByCategory(): Map<DhikrCategory, Int> {
        val grand = store.grandTotals(DhikrRepository.all)
        return DhikrRepository.sections.associateWith { category ->
            DhikrRepository.byCategory(category).sumOf { grand[it.id] ?: 0 }
        }
    }

    fun targetOf(dhikr: Dhikr): Int = targets[dhikr.id] ?: dhikr.target

    /** يغيّر هدف الذكر في أي وقت. العدّاد المحفوظ لا يُمسح حتى لو الهدف أصغر. */
    fun setTarget(dhikr: Dhikr, value: Int) {
        store.setTarget(dhikr, value)
        targets = DhikrRepository.all.associate { it.id to store.target(it) }
    }

    fun setHaptics(enabled: Boolean) {
        hapticsEnabled = enabled
        store.hapticsEnabled = enabled
    }

    fun changeReminder(enabled: Boolean) {
        reminderEnabled = enabled
        store.reminderEnabled = enabled
        if (enabled) {
            ReminderScheduler.schedule(getApplication(), reminderHour, reminderMinute)
        } else {
            ReminderScheduler.cancel(getApplication())
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        reminderHour = hour
        reminderMinute = minute
        store.reminderHour = hour
        store.reminderMinute = minute
        if (reminderEnabled) {
            ReminderScheduler.schedule(getApplication(), hour, minute)
        }
    }

    fun currentStreak(): Int =
        Streaks.currentStreak(store.activeDays(day), day)

    fun lastDays(count: Int): List<String> = DayKey.lastDays(count, day)

    fun filledDays(count: Int): Set<String> {
        val days = DayKey.lastDays(count, day)
        return days.filter { store.dayTotal(it) > 0 }.toSet()
    }

    fun grandTotals(): Map<String, Int> = store.grandTotals(DhikrRepository.all)

    fun grandTotal(): Int = store.grandTotal()

    // ---------- التحديث ----------

    /**
     * يفحص GitHub Releases. [manual] = فحص من زر الإعدادات (يتجاوز مدة الـ٢٤ ساعة).
     * الفشل في الفحص التلقائي صامت تمامًا.
     */
    fun checkForUpdates(manual: Boolean) {
        if (updateState is UpdateUiState.Checking) return
        val now = System.currentTimeMillis()
        if (!manual && !UpdateChecker.shouldCheck(store.lastUpdateCheck, now)) return

        store.lastUpdateCheck = now
        updateState = UpdateUiState.Checking

        viewModelScope.launch {
            val info = withContext(Dispatchers.IO) {
                runCatching { UpdateChecker.fetchLatest() }.getOrNull()
            }
            updateState = when {
                info == null ->
                    if (manual) UpdateUiState.Failed("معرفناش نوصل للتحديثات. اتأكد من النت وجرّب تاني.")
                    else UpdateUiState.Idle

                UpdateChecker.isNewer(
                    remoteCode = info.versionCode,
                    remoteName = info.versionName,
                    currentCode = BuildConfig.VERSION_CODE,
                    currentName = BuildConfig.VERSION_NAME
                ) -> UpdateUiState.Available(info)

                else -> UpdateUiState.UpToDate
            }
        }
    }

    fun downloadUpdate(info: UpdateInfo) {
        if (updateState is UpdateUiState.Downloading) return
        updateState = UpdateUiState.Downloading(info, 0)
        viewModelScope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    ApkUpdater.download(getApplication(), info) { percent ->
                        updateState = UpdateUiState.Downloading(info, percent)
                    }
                }
            }
            result
                .onSuccess { file ->
                    downloadedApk = file
                    updateState = UpdateUiState.Ready(info)
                }
                .onFailure {
                    downloadedApk = null
                    updateState = UpdateUiState.Failed("التنزيل مكنش تمام. جرّب تاني بعدين.")
                }
        }
    }

    /** يفتح مثبّت الحزمة. بيرجع false لو محتاج المستخدم يسمح بالتثبيت الأول. */
    fun installDownloaded(context: Context): Boolean {
        val file = downloadedApk ?: return false
        return runCatching {
            if (ApkUpdater.needsInstallPermission(context)) {
                ApkUpdater.openInstallPermissionSettings(context)
                false
            } else {
                ApkUpdater.install(context, file)
                true
            }
        }.getOrDefault(false)
    }

    fun dismissUpdate() {
        updateState = UpdateUiState.Idle
    }
}
