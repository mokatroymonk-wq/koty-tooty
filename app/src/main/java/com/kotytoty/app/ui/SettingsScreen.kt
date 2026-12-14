package com.kotytoty.app.ui

import android.Manifest
import android.app.TimePickerDialog
import android.content.Context
import android.os.Build
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.kotytoty.app.AppViewModel
import com.kotytoty.app.UpdateUiState
import com.kotytoty.app.data.Dhikr
import com.kotytoty.app.data.DhikrRepository
import com.kotytoty.app.notifications.ReminderNotifications

@Composable
fun SettingsScreen(vm: AppViewModel) {
    val context = LocalContext.current
    var showResetDialog by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Dhikr?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        vm.changeReminder(granted)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionCard {
                Column(Modifier.fillMaxWidth()) {
                    SettingSwitchRow(
                        title = "اهتزاز خفيف عند العدّ",
                        subtitle = "اهتزازة صغيرة مع كل دوسة على الكارت",
                        checked = vm.hapticsEnabled,
                        onCheckedChange = { vm.setHaptics(it) }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    )
                    SettingSwitchRow(
                        title = "تذكير يومي",
                        subtitle = "إشعار واحد في اليوم يفضل باقي الأذكار",
                        checked = vm.reminderEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled) {
                                ReminderNotifications.ensureChannel(context)
                                if (needsNotificationPermission(context)) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    vm.changeReminder(true)
                                }
                            } else {
                                vm.changeReminder(false)
                            }
                        }
                    )
                    if (vm.reminderEnabled) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showTimePicker(context, vm.reminderHour, vm.reminderMinute) { hour, minute ->
                                        vm.setReminderTime(hour, minute)
                                    }
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "وقت التذكير",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = Dates.clock(vm.reminderHour, vm.reminderMinute),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "لو صلاحية الإشعارات مقفولة من إعدادات الموبايل، التذكير مش هيظهر.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(DhikrRepository.sections) { category ->
            val dhikrs = DhikrRepository.byCategory(category)
            SectionCard {
                Column(Modifier.fillMaxWidth()) {
                    Text(
                        text = category.emoji + "  " + category.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${ArabicNumbers.of(dhikrs.size)} أذكار — دوس «تعديل» عشان تغيّر عدد أي ذكر.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    for (dhikr in dhikrs) {
                        TargetRow(
                            dhikr = dhikr,
                            target = vm.targets[dhikr.id] ?: dhikr.target,
                            onEdit = { editing = dhikr }
                        )
                    }
                }
            }
        }

        item {
            SectionCard {
                Column(Modifier.fillMaxWidth()) {
                    Text(
                        text = "أرقامك",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "تصفير أرقام النهاردة مش هيمسح الإجمالي ولا السلسلة القديمة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { showResetDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        Text("تصفير أرقام النهاردة", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        item {
            SectionCard {
                Column(Modifier.fillMaxWidth()) {
                    Text(
                        text = "تحديث التطبيق",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "نسختك الحالية ${ArabicNumbers.of(vm.versionName)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { vm.checkForUpdates(manual = true) },
                        enabled = vm.updateState !is UpdateUiState.Checking &&
                            vm.updateState !is UpdateUiState.Downloading,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        Text(
                            text = if (vm.updateState is UpdateUiState.Checking) "بندوّر على تحديث…" else "تحقق من التحديث",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    UpdateStatusText(vm.updateState)
                }
            }
        }

        item {
            Text(
                text = "كوتي توتي بيشتغل أوفلاين بالكامل. الإنترنت مستخدم بس لفحص التحديث وتنزيله، من غير إعلانات ولا حساب.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    editing?.let { dhikr ->
        TargetDialog(
            dhikr = dhikr,
            current = vm.targetOf(dhikr),
            onDismiss = { editing = null },
            onConfirm = { value ->
                vm.setTarget(dhikr, value)
                editing = null
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("تصفير أرقام النهاردة؟") },
            text = { Text("هيتم تصفير عدّادات كل الأقسام لليوم الحالي فقط.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.resetToday()
                    showResetDialog = false
                }) { Text("تمام، صفّر") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun UpdateStatusText(state: UpdateUiState) {
    val text = when (state) {
        is UpdateUiState.UpToDate -> "نسختك أحدث نسخة. 👍"
        is UpdateUiState.Failed -> state.message
        is UpdateUiState.Available -> "فيه نسخة جديدة ${ArabicNumbers.of(state.info.versionName)}."
        is UpdateUiState.Downloading -> "بننزّل النسخة الجديدة… ${ArabicNumbers.of(state.percent)}٪"
        is UpdateUiState.Ready -> "التنزيل خلص. دوس «ثبّت» في شاشة التثبيت."
        else -> null
    } ?: return

    Spacer(Modifier.height(8.dp))
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun TargetRow(dhikr: Dhikr, target: Int, onEdit: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = dhikr.text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = ArabicNumbers.of(target),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        TextButton(onClick = onEdit, contentPadding = PaddingValues(horizontal = 8.dp)) {
            Text("تعديل", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private fun needsNotificationPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) != android.content.pm.PackageManager.PERMISSION_GRANTED

private fun showTimePicker(
    context: Context,
    hour: Int,
    minute: Int,
    onPicked: (Int, Int) -> Unit
) {
    TimePickerDialog(
        context,
        { _, pickedHour, pickedMinute -> onPicked(pickedHour, pickedMinute) },
        hour,
        minute,
        DateFormat.is24HourFormat(context)
    ).show()
}
