package com.sailxx.fitter.notify

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PendingAlarmTest {
    @Test fun keepsOnlyEnabledUnchangedRecentlyDueAlarms() {
        val now = 20_000_000L
        assertTrue(preservePendingAlarm(true, true, now - 60_000L, now))
        assertTrue(preservePendingAlarm(true, true, now + 15_000L, now))
        assertFalse(preservePendingAlarm(false, true, now - 60_000L, now))
        assertFalse(preservePendingAlarm(true, false, now - 60_000L, now))
        assertFalse(preservePendingAlarm(true, true, now + 60_000L, now))
        assertFalse(preservePendingAlarm(true, true, now - 3 * 60 * 60_000L, now))
    }
}
