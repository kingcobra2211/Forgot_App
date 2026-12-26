package com.example

import com.example.data.repository.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class ReminderSchedulerTest {

    @Test
    fun nextDailyTime_futureTimeToday_staysToday() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 26, 7, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val result = ReminderScheduler.nextDailyTime("08:30 AM", now.timeInMillis)
        assertNotNull(result)
        val cal = Calendar.getInstance().apply { timeInMillis = result!! }
        assertEquals(26, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(8, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, cal.get(Calendar.MINUTE))
    }

    @Test
    fun nextDailyTime_pastTimeToday_shiftsToTomorrow() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 26, 22, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val result = ReminderScheduler.nextDailyTime("09:00 PM", now.timeInMillis)
        assertNotNull(result)
        val cal = Calendar.getInstance().apply { timeInMillis = result!! }
        assertEquals(27, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(21, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, cal.get(Calendar.MINUTE))
        assertTrue(result!! > now.timeInMillis)
    }

    @Test
    fun nextDailyTime_invalidFormat_returnsNull() {
        assertNull(ReminderScheduler.nextDailyTime("25:99 XX"))
        assertNull(ReminderScheduler.nextDailyTime(""))
    }

    @Test
    fun nextDailyTimeFrom_pastTimestamp_shiftsToFuture() {
        val past = Calendar.getInstance().apply {
            set(2026, Calendar.JANUARY, 1, 10, 15, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 26, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val result = ReminderScheduler.nextDailyTimeFrom(past.timeInMillis, now.timeInMillis)
        val cal = Calendar.getInstance().apply { timeInMillis = result }
        assertEquals(27, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(10, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(15, cal.get(Calendar.MINUTE))
    }
}
