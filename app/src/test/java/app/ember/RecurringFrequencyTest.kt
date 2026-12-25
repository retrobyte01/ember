package app.ember

import app.ember.domain.model.RecurringFrequency
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class RecurringFrequencyTest {
    @Test
    fun advancesWeeklyMonthlyAndYearlyCorrectly() {
        val jan31 = LocalDate.of(2026, 1, 31).toEpochDay()
        assertEquals(LocalDate.of(2026, 2, 7).toEpochDay(), RecurringFrequency.WEEKLY.advance(jan31))
        // Java LocalDate.plusMonths clamps Feb 28 cleanly instead of drifting
        assertEquals(LocalDate.of(2026, 2, 28).toEpochDay(), RecurringFrequency.MONTHLY.advance(jan31))
        assertEquals(LocalDate.of(2027, 1, 31).toEpochDay(), RecurringFrequency.YEARLY.advance(jan31))
    }
}
