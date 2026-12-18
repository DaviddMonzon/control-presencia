package software.ulpgc.attendance.presenceservice.architecture.domain;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class WorkingTimeLimitsTest {
    private static final Duration HOUR = Duration.ofHours(1);
    private static final Duration MINUTE = Duration.ofMinutes(1);

    @Test
    void statutoryLimitsAreTheOnesOfTheWorkersStatute() {
        assertEquals(new WorkingTimeLimits(Duration.ofHours(12), Duration.ofHours(9), Duration.ofHours(6), Duration.ofMinutes(15), false),
                WorkingTimeLimits.statutory());
    }

    @Test
    void breaksAreOnlyCheckedWhenTheyAreClocked() {
        assertFalse(WorkingTimeLimits.statutory().clockedBreaks());
        assertTrue(WorkingTimeLimits.statutory().withClockedBreaks().clockedBreaks());
    }

    @Test
    void needsAllItsLimits() {
        assertThrows(IllegalArgumentException.class, () -> new WorkingTimeLimits(null, HOUR, HOUR, MINUTE, false));
        assertThrows(IllegalArgumentException.class, () -> new WorkingTimeLimits(HOUR, null, HOUR, MINUTE, false));
        assertThrows(IllegalArgumentException.class, () -> new WorkingTimeLimits(HOUR, HOUR, null, MINUTE, false));
        assertThrows(IllegalArgumentException.class, () -> new WorkingTimeLimits(HOUR, HOUR, HOUR, null, false));
    }

    @Test
    void breakMustBeShorterThanTheWorkBeforeIt() {
        assertThrows(IllegalArgumentException.class, () -> new WorkingTimeLimits(HOUR, HOUR, HOUR, HOUR, false));
        assertThrows(IllegalArgumentException.class, () -> new WorkingTimeLimits(HOUR, HOUR, HOUR, HOUR.plusMinutes(1), false));
    }

    @Test
    void limitsMustBePositive() {
        assertThrows(IllegalArgumentException.class, () -> new WorkingTimeLimits(Duration.ZERO, HOUR, HOUR, MINUTE, false));
        assertThrows(IllegalArgumentException.class, () -> new WorkingTimeLimits(HOUR, HOUR.negated(), HOUR, MINUTE, false));
        assertThrows(IllegalArgumentException.class, () -> new WorkingTimeLimits(HOUR, HOUR, Duration.ZERO, MINUTE, false));
        assertThrows(IllegalArgumentException.class, () -> new WorkingTimeLimits(HOUR, HOUR, HOUR, HOUR.negated(), false));
    }
}
