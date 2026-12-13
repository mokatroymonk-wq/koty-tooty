package com.kotytoty.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ArabicNumbersTest {

    @Test
    fun `converts digits to arabic-indic`() {
        assertEquals("٠", ArabicNumbers.of(0))
        assertEquals("١٠٠", ArabicNumbers.of(100))
        assertEquals("٣٢٠", ArabicNumbers.of(320))
        assertEquals("٥٠٠", ArabicNumbers.of(500))
        assertEquals("١٢٣٤٥٦٧٨٩٠", ArabicNumbers.of("1234567890"))
    }

    @Test
    fun `clock text is arabic`() {
        assertEquals("٩:٠٠ م", ArabicNumbers.of(9) + ":٠٠ م")
    }
}
