package software.ulpgc.attendance.presenceservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ClockingTest {
    private static final LocalDateTime TIME = LocalDateTime.of(2026, 12, 14, 8, 0);

    @Test
    void needsATimeAndAType() {
        assertThrows(IllegalArgumentException.class, () -> new Clocking(null, ClockingType.IN));
        assertThrows(IllegalArgumentException.class, () -> new Clocking(TIME, null));
    }

    @Test
    void knowsWhetherItIsAnEntry() {
        assertTrue(new Clocking(TIME, ClockingType.IN).isIn());
        assertFalse(new Clocking(TIME, ClockingType.OUT).isIn());
    }
}
