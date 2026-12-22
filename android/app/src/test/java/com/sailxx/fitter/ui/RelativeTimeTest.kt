package com.sailxx.fitter.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class RelativeTimeTest {
    @Test fun formatsRussianPlurals() {
        val now = 100_000_000L
        assertEquals("только что", relativeUpdated(now, now, "ru"))
        assertEquals("1 минуту назад", relativeUpdated(now - 60_000, now, "ru"))
        assertEquals("2 минуты назад", relativeUpdated(now - 120_000, now, "ru"))
        assertEquals("11 минут назад", relativeUpdated(now - 660_000, now, "ru"))
        assertEquals("1 час назад", relativeUpdated(now - 3_600_000, now, "ru"))
    }
    @Test fun formatsEnglishAndFutureTime() {
        val now = 100_000_000L
        assertEquals("just now", relativeUpdated(now + 1000, now, "en"))
        assertEquals("1 minute ago", relativeUpdated(now - 60_000, now, "en"))
        assertEquals("2 hours ago", relativeUpdated(now - 7_200_000, now, "en"))
    }
}
