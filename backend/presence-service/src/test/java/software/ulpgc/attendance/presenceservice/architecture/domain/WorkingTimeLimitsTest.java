package software.ulpgc.attendance.presenceservice.architecture.domain;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class WorkingTimeLimitsTest {
    private static final Duration HOUR = Duration.ofHours(1);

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
        assertThrows(IllegalArgumentException.class, () -> new WorkingTimeLimits(null, HOUR, HOUR, HOUR, false));
        assertThrows(IllegalArgumentException.class, () -> new WorkingTimeLimits(HOUR, null, HOUR, HOUR, false));
        assertThrows(IllegalArgumentException.class, () -> new WorkingTimeLimits(HOUR, HOUR, null, HOUR, false));
        assertThrows(IllegalArgumentException.class, () -> new WorkingTimeLimits(HOUR, HOUR, HOUR, null, false));
    }

    @Test
    void limitsMustBePositive() {
        assertThrows(IllegalArgumentException.class, () -> new WorkingTimeLimits(Duration.ZERO, HOUR, HOUR, HOUR, false));
        assertThrows(IllegalArgumentException.class, () -> new WorkingTimeLimits(HOUR, HOUR.negated(), HOUR, HOUR, false));
        assertThrows(IllegalArgumentException.class, () -> new WorkingTimeLimits(HOUR, HOUR, Duration.ZERO, HOUR, false));
        assertThrows(IllegalArgumentException.class, () -> new WorkingTimeLimits(HOUR, HOUR, HOUR, HOUR.negated(), false));
    }
}
