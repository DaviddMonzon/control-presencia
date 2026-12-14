package software.ulpgc.attendance.presenceservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class WorkedPeriodTest {
    private static final LocalDateTime EIGHT = LocalDateTime.of(2026, 12, 14, 8, 0);
    private static final ScheduledPeriod MORNING = new ScheduledPeriod(EIGHT, EIGHT.plusHours(7));

    @Test
    void needsAStartAndAnOptionalEnd() {
        assertThrows(IllegalArgumentException.class, () -> new WorkedPeriod(null, Optional.empty()));
        assertThrows(IllegalArgumentException.class, () -> new WorkedPeriod(EIGHT, null));
    }

    @Test
    void mustEndAfterItStarts() {
        assertThrows(IllegalArgumentException.class, () -> new WorkedPeriod(EIGHT, Optional.of(EIGHT)));
    }

    @Test
    void periodWithoutEndIsOpenAndCountsNoTime() {
        WorkedPeriod open = new WorkedPeriod(EIGHT, Optional.empty());
        assertTrue(open.isOpen());
        assertEquals(Duration.ZERO, open.length());
    }

    @Test
    void closedPeriodCountsItsLength() {
        assertEquals(Duration.ofMinutes(90), new WorkedPeriod(EIGHT, Optional.of(EIGHT.plusMinutes(90))).length());
    }

    @Test
    void overlapsAScheduledPeriodItShares() {
        assertTrue(new WorkedPeriod(EIGHT.minusMinutes(5), Optional.of(EIGHT.plusMinutes(1))).overlaps(MORNING));
        assertTrue(new WorkedPeriod(EIGHT.plusHours(6), Optional.empty()).overlaps(MORNING));
    }

    @Test
    void doesNotOverlapAPeriodItOnlyTouches() {
        assertFalse(new WorkedPeriod(EIGHT.minusHours(1), Optional.of(EIGHT)).overlaps(MORNING));
        assertFalse(new WorkedPeriod(EIGHT.plusHours(7), Optional.empty()).overlaps(MORNING));
    }
}
