package com.kotytoty.app.ui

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kotytoty.app.AppViewModel
import com.kotytoty.app.data.Dhikr
import com.kotytoty.app.data.DhikrCategory
import com.kotytoty.app.data.DhikrRepository
import com.kotytoty.app.ui.components.DhikrCard

/** شاشة قسم واحد: أذكاره بس، بعدّاداتها وأعدادها. */
@Composable
fun SectionScreen(
    vm: AppViewModel,
    category: DhikrCategory,
    onBack: () -> Unit
) {
    val dhikrs = remember(category) { DhikrRepository.byCategory(category) }
    var editing by remember { mutableStateOf<Dhikr?>(null) }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 16.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "رجوع",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(40.dp)
                    .clickable(onClick = onBack)
                    .padding(8.dp)
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = category.emoji + "  " + category.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${ArabicNumbers.of(dhikrs.size)} أذكار • ${ArabicNumbers.of(vm.sectionToday(category))} من ${ArabicNumbers.of(vm.sectionTarget(category))}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(dhikrs, key = { it.id }) { dhikr ->
                DhikrCard(
                    dhikr = dhikr,
                    count = vm.counts[dhikr.id] ?: 0,
                    target = vm.targetOf(dhikr),
                    hapticsEnabled = vm.hapticsEnabled,
                    onIncrement = { vm.add(dhikr, 1) },
                    onDecrement = { vm.add(dhikr, -1) },
                    onEditTarget = { editing = dhikr }
                )
            }
            item {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "النصوص من حصن المسلم. العدد الافتراضي هو عدد المرات الوارد في السنة، وتقدر تغيّره من «تعديل العدد».",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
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
}
