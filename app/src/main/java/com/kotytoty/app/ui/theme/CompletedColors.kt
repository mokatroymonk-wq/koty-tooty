package com.kotytoty.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** لون علامة الإكمال (أخضر) يتكيف مع الوضع الليلي. */
@Composable
fun completedContentColor(): Color =
    if (isSystemInDarkTheme()) CompletedGreenDark else CompletedGreen

/** خلفية الكارت المكتمل. */
@Composable
fun completedContainerColor(): Color =
    if (isSystemInDarkTheme()) Color(0xFF12352B) else Color(0xFFDFF1E6)
