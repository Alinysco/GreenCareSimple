package com.greencare

import com.greencare.data.repository.CareScheduleLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CareScheduleLogicTest {

    private val dayMs = 86_400_000L

    @Test
    fun detectsOverdueAndTodayAccurately() {
        val now = 1_796_000_000_000L
        val yesterday = CareScheduleLogic.startOfDayMillis(now) - dayMs
        val todayNoon = CareScheduleLogic.startOfDayMillis(now) + (12 * 3600_000L)

        assertTrue(CareScheduleLogic.isOverdue(yesterday, isCompleted = false, now = now))
        assertFalse(CareScheduleLogic.isOverdue(yesterday, isCompleted = true, now = now))
        assertTrue(CareScheduleLogic.isDueToday(todayNoon, isCompleted = false, now = now))
        assertFalse(CareScheduleLogic.isDueToday(yesterday, isCompleted = false, now = now))
    }

    @Test
    fun computesNextRecurringDateWithMinimumOneDay() {
        val base = 1_796_000_000_000L
        assertEquals(base + 7 * dayMs, CareScheduleLogic.computeNextOccurrence(base, 7))
        assertEquals(base + dayMs, CareScheduleLogic.computeNextOccurrence(base, 0))
    }

    @Test
    fun combinesDateAndValidTimeOrRejectsInvalidTime() {
        val base = 1_796_000_000_000L
        val combined = requireNotNull(CareScheduleLogic.combineDateAndTime(base, "09:15"))
        assertEquals("09:15", CareScheduleLogic.formatTime(combined))
        assertNull(CareScheduleLogic.combineDateAndTime(base, "25:00"))
        assertNull(CareScheduleLogic.combineDateAndTime(base, "12:60"))
        assertNull(CareScheduleLogic.combineDateAndTime(base, "9:5"))
    }
}
