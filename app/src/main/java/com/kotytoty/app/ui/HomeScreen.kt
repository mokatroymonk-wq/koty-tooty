package com.kotytoty.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kotytoty.app.AppViewModel
import com.kotytoty.app.data.Dhikr
import com.kotytoty.app.data.DhikrRepository
import com.kotytoty.app.ui.components.DhikrCard

@Composable
fun HomeScreen(vm: AppViewModel) {
    val counts = vm.counts
    val targets = vm.targets
    var editing by remember { mutableStateOf<Dhikr?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(DhikrRepository.all, key = { it.id }) { dhikr ->
            DhikrCard(
                dhikr = dhikr,
                count = counts[dhikr.id] ?: 0,
                target = targets[dhikr.id] ?: dhikr.target,
                hapticsEnabled = vm.hapticsEnabled,
                onIncrement = { vm.add(dhikr, 1) },
                onDecrement = { vm.add(dhikr, -1) },
                onEditTarget = { editing = dhikr }
            )
        }
        item {
            Text(
                text = "دوسة على الكارت تزيد واحد، ودوسة طويلة تنقص واحد.",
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
}
