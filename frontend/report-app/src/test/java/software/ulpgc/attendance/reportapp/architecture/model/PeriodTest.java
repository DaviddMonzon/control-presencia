package software.ulpgc.attendance.reportapp.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PeriodTest {
    private static final LocalDate FIRST = LocalDate.of(2026, 12, 1);

    @Test
    void endBeforeStartIsReversed() {
        assertTrue(new Period(FIRST, FIRST.minusDays(1)).isReversed());
        assertFalse(new Period(FIRST, FIRST).isReversed());
    }

    @Test
    void thirtyOneDaysIsTheLongestPeriod() {
        assertFalse(new Period(FIRST, FIRST.plusDays(30)).isTooLong());
        assertTrue(new Period(FIRST, FIRST.plusDays(31)).isTooLong());
    }

    @Test
    void periodCanEndToday() {
        assertFalse(new Period(FIRST, FIRST).endsAfter(FIRST));
        assertTrue(new Period(FIRST, FIRST.plusDays(1)).endsAfter(FIRST));
    }
}
