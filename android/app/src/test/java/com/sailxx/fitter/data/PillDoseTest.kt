package com.sailxx.fitter.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PillDoseTest {
    @Test fun onlyTakenAndSkippedAreResolved() {
        fun dose(status: String) = PillDose("id", "name", "", "09:00", status)
        listOf("", "sent", "snooze").forEach { assertTrue(it, dose(it).pending) }
        listOf("taken", "skip").forEach { assertFalse(it, dose(it).pending) }
    }
}
