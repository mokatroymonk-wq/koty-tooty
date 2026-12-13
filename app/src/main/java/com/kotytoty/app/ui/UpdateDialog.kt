package com.kotytoty.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.kotytoty.app.AppViewModel
import com.kotytoty.app.UpdateUiState

/** ديالوج التحديث: يظهر لما يكون فيه نسخة أحدث، أو أثناء التنزيل، أو بعد ما يخلص. */
@Composable
fun UpdateDialog(vm: AppViewModel) {
    val context = LocalContext.current
    val state = vm.updateState
    var permissionHint by remember { mutableStateOf(false) }

    when (state) {
        is UpdateUiState.Available -> AlertDialog(
            onDismissRequest = { vm.dismissUpdate() },
            title = { Text("فيه نسخة جديدة ${ArabicNumbers.of(state.info.versionName)}") },
            text = {
                Column {
                    Text("تنزّلها دلوقتي؟")
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "التنزيل بيحتاج نت. بعد ما يخلص، شاشة التثبيت هتفتح وتدوس «تحديث». أرقامك هتفضل زي ما هي.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { vm.downloadUpdate(state.info) }) { Text("نزّل التحديث") }
            },
            dismissButton = {
                TextButton(onClick = { vm.dismissUpdate() }) { Text("بعدين") }
            }
        )

        is UpdateUiState.Downloading -> AlertDialog(
            onDismissRequest = { },
            title = { Text("بننزّل النسخة الجديدة") },
            text = {
                Column {
                    Text("${ArabicNumbers.of(state.percent)}٪")
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { state.percent / 100f },
                        modifier = Modifier.fillMaxWidth(),
                        strokeCap = StrokeCap.Round
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "سيب التطبيق مفتوح لحد ما التنزيل يخلص.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {}
        )

        is UpdateUiState.Ready -> AlertDialog(
            onDismissRequest = { },
            title = { Text("النسخة الجديدة نزلت") },
            text = {
                Column {
                    Text("دوس «ثبّت الآن»، وبعدها دوس «تحديث» في شاشة التثبيت. مفيش داعي تلغي التسطيب.")
                    if (permissionHint) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "فعّل «تثبيت تطبيقات غير معروفة» لكوتي توتي، وبعدها ارجع ودوس «ثبّت الآن» تاني.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val opened = vm.installDownloaded(context)
                    permissionHint = !opened
                }) { Text("ثبّت الآن") }
            },
            dismissButton = {
                TextButton(onClick = { vm.dismissUpdate() }) { Text("بعدين") }
            }
        )

        is UpdateUiState.Failed -> AlertDialog(
            onDismissRequest = { vm.dismissUpdate() },
            title = { Text("التحديث مش تمام") },
            text = { Text(state.message) },
            confirmButton = {
                TextButton(onClick = { vm.dismissUpdate() }) { Text("تمام") }
            }
        )

        else -> Unit
    }
}
