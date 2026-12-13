package com.kotytoty.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kotytoty.app.data.Dhikr
import com.kotytoty.app.data.DhikrStore

/** اختيارات سريعة للعدد + خانة عدد مخصص. */
@Composable
fun TargetDialog(
    dhikr: Dhikr,
    current: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var text by remember(dhikr.id, current) { mutableStateOf(current.toString()) }
    val value = text.toIntOrNull()
    val valid = value != null && value in DhikrStore.MIN_TARGET..DhikrStore.MAX_TARGET

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("عدد «${dhikr.text}»") },
        text = {
            Column(Modifier.fillMaxWidth()) {
                Text(
                    text = "اختار عدد سريع، أو اكتب أي عدد من ١ إلى ١٠٠٠٠.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(33, 50, 100, 1000).forEach { quick ->
                        FilterChip(
                            selected = value == quick,
                            onClick = { text = quick.toString() },
                            label = { Text(ArabicNumbers.of(quick)) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { new ->
                        text = new.filter { it in '0'..'9' || it in '٠'..'٩' }
                            .map { toLatin(it) }
                            .joinToString("")
                            .take(5)
                    },
                    label = { Text("عدد تاني") },
                    singleLine = true,
                    isError = text.isNotEmpty() && !valid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                if (!valid && text.isNotEmpty()) {
                    Text(
                        text = "اكتب عدد من ١ إلى ١٠٠٠٠.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid,
                onClick = { onConfirm(value ?: current) }
            ) { Text("احفظ") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

private fun toLatin(char: Char): Char =
    if (char in '٠'..'٩') ('0' + (char - '٠')) else char
