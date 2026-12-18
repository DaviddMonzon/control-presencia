package software.ulpgc.attendance.scheduleservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ScheduledPeriodTest {
    private static final LocalDateTime MONDAY_EIGHT = LocalDateTime.of(2026, 12, 7, 8, 0);

    @Test
    void keepsItsStartAndEnd() {
        ScheduledPeriod period = new ScheduledPeriod("Night", MONDAY_EIGHT, MONDAY_EIGHT.plusHours(7));
        assertEquals(MONDAY_EIGHT, period.start());
        assertEquals(MONDAY_EIGHT.plusHours(7), period.end());
    }

    @Test
    void acceptsAPeriodThatCrossesMidnight() {
        assertDoesNotThrow(() -> new ScheduledPeriod("Night", MONDAY_EIGHT.withHour(23), MONDAY_EIGHT.plusDays(1).withHour(7)));
    }

    @Test
    void rejectsAnEndEqualToTheStart() {
        assertThrows(IllegalArgumentException.class, () -> new ScheduledPeriod("Night", MONDAY_EIGHT, MONDAY_EIGHT));
    }

    @Test
    void rejectsAnEndBeforeTheStart() {
        assertThrows(IllegalArgumentException.class, () -> new ScheduledPeriod("Night", MONDAY_EIGHT, MONDAY_EIGHT.minusHours(1)));
    }

    @Test
    void rejectsAMissingStart() {
        assertThrows(IllegalArgumentException.class, () -> new ScheduledPeriod("Night", null, MONDAY_EIGHT));
    }

    @Test
    void rejectsAMissingEnd() {
        assertThrows(IllegalArgumentException.class, () -> new ScheduledPeriod("Night", MONDAY_EIGHT, null));
    }

    @Test
    void keepsItsLabel() {
        assertEquals("Night", new ScheduledPeriod("Night", MONDAY_EIGHT, MONDAY_EIGHT.plusHours(8)).label());
    }

    @Test
    void rejectsAMissingLabel() {
        assertThrows(IllegalArgumentException.class, () -> new ScheduledPeriod(null, MONDAY_EIGHT, MONDAY_EIGHT.plusHours(8)));
    }

    @Test
    void rejectsABlankLabel() {
        assertThrows(IllegalArgumentException.class, () -> new ScheduledPeriod(" ", MONDAY_EIGHT, MONDAY_EIGHT.plusHours(8)));
    }

    @Test
    void isNotOnCallByDefault() {
        assertFalse(new ScheduledPeriod("Night", MONDAY_EIGHT, MONDAY_EIGHT.plusHours(8)).onCall());
    }

    @Test
    void onCallCopyKeepsItsLabelAndTimes() {
        ScheduledPeriod period = new ScheduledPeriod("Night", MONDAY_EIGHT, MONDAY_EIGHT.plusHours(8));
        assertEquals(new ScheduledPeriod("Night", MONDAY_EIGHT, MONDAY_EIGHT.plusHours(8), true), period.asOnCall());
    }
}
