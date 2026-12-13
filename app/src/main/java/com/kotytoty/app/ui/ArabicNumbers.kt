package com.kotytoty.app.ui

/** تحويل الأرقام إلى أرقام عربية-هندية (٠١٢٣٤٥٦٧٨٩). */
object ArabicNumbers {
    private val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    fun of(value: Int): String = buildString {
        for (char in value.toString()) {
            if (char in '0'..'9') append(digits[char - '0']) else append(char)
        }
    }

    fun of(value: Long): String = of(value.toString())

    fun of(value: String): String = buildString {
        for (char in value) {
            if (char in '0'..'9') append(digits[char - '0']) else append(char)
        }
    }
}
