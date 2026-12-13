package com.kotytoty.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.kotytoty.app.R

// خط Tajawal — رخصة SIL OFL (ملف الترخيص في licenses/Tajawal-OFL.txt)
val Tajawal = FontFamily(
    Font(R.font.tajawal_regular, FontWeight.Normal),
    Font(R.font.tajawal_medium, FontWeight.Medium),
    Font(R.font.tajawal_bold, FontWeight.Bold)
)

private val base = TextStyle(fontFamily = Tajawal, lineHeight = 26.sp)

val AppTypography = Typography(
    headlineLarge = base.copy(fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 38.sp),
    headlineMedium = base.copy(fontSize = 26.sp, fontWeight = FontWeight.Bold, lineHeight = 34.sp),
    headlineSmall = base.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 30.sp),
    titleLarge = base.copy(fontSize = 22.sp, fontWeight = FontWeight.Medium, lineHeight = 32.sp),
    titleMedium = base.copy(fontSize = 18.sp, fontWeight = FontWeight.Medium, lineHeight = 26.sp),
    titleSmall = base.copy(fontSize = 16.sp, fontWeight = FontWeight.Medium, lineHeight = 24.sp),
    bodyLarge = base.copy(fontSize = 17.sp, lineHeight = 28.sp),
    bodyMedium = base.copy(fontSize = 15.sp, lineHeight = 24.sp),
    bodySmall = base.copy(fontSize = 13.sp, lineHeight = 20.sp),
    labelLarge = base.copy(fontSize = 15.sp, fontWeight = FontWeight.Medium),
    labelMedium = base.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
    labelSmall = base.copy(fontSize = 12.sp, lineHeight = 18.sp)
)
