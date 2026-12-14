package com.kotytoty.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kotytoty.app.AppViewModel
import com.kotytoty.app.data.DhikrCategory
import com.kotytoty.app.data.DhikrRepository

/** الشاشة الرئيسية: شبكة أقسام. كل قسم بيفتح شاشة لوحده. */
@Composable
fun HomeScreen(vm: AppViewModel) {
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    val open = openId?.let { DhikrCategory.byId(it) }

    if (open != null) {
        SectionScreen(vm = vm, category = open, onBack = { openId = null })
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(DhikrRepository.sections, key = { it.id }) { category ->
            SectionTile(
                category = category,
                todayCount = vm.sectionToday(category),
                todayTarget = vm.sectionTarget(category),
                lastRead = vm.sectionLastRead(category),
                total = DhikrRepository.countIn(category),
                onClick = { openId = category.id }
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = "اختار قسم تلاقي أذكاره لوحدها. دوسة على الكارت تزيد واحد، ودوسة طويلة تنقص واحد.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SectionTile(
    category: DhikrCategory,
    todayCount: Int,
    todayTarget: Int,
    lastRead: Long,
    total: Int,
    onClick: () -> Unit
) {
    val fraction = if (todayTarget == 0) 0f else (todayCount.toFloat() / todayTarget).coerceIn(0f, 1f)

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row {
                Text(text = category.emoji, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.fillMaxWidth(0.04f))
                Text(
                    text = ArabicNumbers.of(total) + " أذكار",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = category.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = category.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "${ArabicNumbers.of(todayCount)} من ${ArabicNumbers.of(todayTarget)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Box(Modifier.fillMaxWidth()) {
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round,
                    gapSize = 0.dp,
                    drawStopIndicator = {}
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = LastReadLabel.of(lastRead),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
