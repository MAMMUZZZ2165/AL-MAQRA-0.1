package com.example.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyQuotesCodecTest {

    @Test
    fun encodeAndDecode_roundTripsFields() {
        val encoded = DailyQuotesCodec.encode(
            arabic = "بِسْمِ اللَّهِ",
            translation = "In the name of Allah",
            reference = "Al-Fatihah 1:1"
        )
        val decoded = DailyQuotesCodec.decode(encoded)
        assertNotNull(decoded)
        assertEquals("بِسْمِ اللَّهِ", decoded?.arabic)
        assertEquals("In the name of Allah", decoded?.translation)
        assertEquals("Al-Fatihah 1:1", decoded?.reference)
    }

    @Test
    fun encode_sanitizesSeparatorInsideFields() {
        val encoded = DailyQuotesCodec.encode("ar||x", "tr||y", "ref||z")
        val decoded = DailyQuotesCodec.decode(encoded)
        assertNotNull(decoded)
        assertEquals("ar x", decoded?.arabic)
        assertEquals("tr y", decoded?.translation)
        assertEquals("ref z", decoded?.reference)
    }

    @Test
    fun decode_returnsNullForBlankInput() {
        assertNull(DailyQuotesCodec.decode(""))
        assertNull(DailyQuotesCodec.decode("   "))
        assertNull(DailyQuotesCodec.decode(" || ||Ref"))
    }

    @Test
    fun resolveQuotes_fallsBackToDefaultsWhenEmpty() {
        val resolved = DailyQuotesCodec.resolveQuotes(emptyList())
        assertTrue(resolved.isNotEmpty())
    }
}
