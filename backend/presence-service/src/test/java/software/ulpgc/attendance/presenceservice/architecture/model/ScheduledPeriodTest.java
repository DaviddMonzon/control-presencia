package software.ulpgc.attendance.presenceservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ScheduledPeriodTest {
    private static final LocalDateTime NIGHT = LocalDateTime.of(2026, 12, 14, 22, 0);

    @Test
    void needsAStartAndAnEnd() {
        assertThrows(IllegalArgumentException.class, () -> new ScheduledPeriod(null, NIGHT));
        assertThrows(IllegalArgumentException.class, () -> new ScheduledPeriod(NIGHT, null));
    }

    @Test
    void mustEndAfterItStarts() {
        assertThrows(IllegalArgumentException.class, () -> new ScheduledPeriod(NIGHT, NIGHT));
        assertThrows(IllegalArgumentException.class, () -> new ScheduledPeriod(NIGHT, NIGHT.minusHours(1)));
    }

    @Test
    void nightPeriodStartsOnTheDayItBegins() {
        ScheduledPeriod period = new ScheduledPeriod(NIGHT, NIGHT.plusHours(8));
        assertTrue(period.startsOn(LocalDate.of(2026, 12, 14)));
        assertFalse(period.startsOn(LocalDate.of(2026, 12, 15)));
    }

    @Test
    void lengthCrossesMidnight() {
        assertEquals(Duration.ofHours(8), new ScheduledPeriod(NIGHT, NIGHT.plusHours(8)).lengthUntil(NIGHT.plusDays(1)));
    }

    @Test
    void lengthCountsOnlyUntilTheGivenTime() {
        ScheduledPeriod period = new ScheduledPeriod(NIGHT, NIGHT.plusHours(8));
        assertEquals(Duration.ofHours(3), period.lengthUntil(NIGHT.plusHours(3)));
        assertEquals(Duration.ZERO, period.lengthUntil(NIGHT.minusHours(1)));
    }

    @Test
    void isNotOnCallUnlessSaid() {
        assertFalse(new ScheduledPeriod(NIGHT, NIGHT.plusHours(8)).onCall());
        assertTrue(new ScheduledPeriod(NIGHT, NIGHT.plusHours(24), true).onCall());
    }
}
