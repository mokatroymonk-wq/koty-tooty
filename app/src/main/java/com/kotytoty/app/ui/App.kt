package com.kotytoty.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.CompositionLocalProvider
import com.kotytoty.app.AppViewModel
import com.kotytoty.app.ui.theme.KotyTotyTheme
import com.kotytoty.app.ui.theme.completedContentColor
import kotlinx.coroutines.delay

enum class Screen(val label: String, val icon: ImageVector) {
    HOME("الأذكار", Icons.Filled.Home),
    STREAK("السلسلة", Icons.Filled.DateRange),
    SETTINGS("الإعدادات", Icons.Filled.Settings)
}

@Composable
fun KotyTotyRoot(vm: AppViewModel) {
    KotyTotyTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            var screen by rememberSaveable { mutableStateOf(Screen.HOME) }

            // تصفير تلقائي عند منتصف الليل المحلي حتى لو التطبيق مفتوح.
            LaunchedEffect(vm.day) {
                delay(com.kotytoty.app.data.DayKey.millisUntilMidnight())
                vm.refreshDay()
            }

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        Screen.entries.forEach { item ->
                            NavigationBarItem(
                                selected = screen == item,
                                onClick = { screen = item },
                                icon = { Icon(item.icon, contentDescription = item.label) },
                                label = { Text(item.label, style = MaterialTheme.typography.labelMedium) }
                            )
                        }
                    }
                }
            ) { padding ->
                Column(Modifier.fillMaxSize().padding(padding)) {
                    AppHeader(vm)
                    when (screen) {
                        Screen.HOME -> HomeScreen(vm)
                        Screen.STREAK -> StreakScreen(vm)
                        Screen.SETTINGS -> SettingsScreen(vm)
                    }
                }
            }

            // ديالوج التحديث يظهر فوق أي شاشة.
            UpdateDialog(vm)
        }
    }
}

@Composable
private fun AppHeader(vm: AppViewModel) {
    val totalToday = vm.totalToday
    val totalTarget = vm.totalTarget
    val fraction = if (totalTarget == 0) 0f else (totalToday.toFloat() / totalTarget).coerceIn(0f, 1f)
    val done = totalToday >= totalTarget

    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 10.dp)
    ) {
        Text(
            text = "كوتي توتي",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "${vm.hijriDate}  •  ${vm.gregorianDate}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "اليوم ${ArabicNumbers.of(totalToday)} من ${ArabicNumbers.of(totalTarget)}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (done) {
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "✓",
                    style = MaterialTheme.typography.titleSmall,
                    color = completedContentColor()
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = if (done) completedContentColor() else MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {}
        )
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    androidx.compose.material3.Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Box(Modifier.padding(16.dp)) { content() }
    }
}

@Composable
fun VerticalSpacer(height: Int) {
    Spacer(Modifier.height(height.dp))
}

@Composable
fun RowArrangement() = Arrangement.spacedBy(8.dp)
