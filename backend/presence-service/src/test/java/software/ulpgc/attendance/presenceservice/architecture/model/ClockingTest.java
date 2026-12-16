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
        assertTrue(Clocking.in(TIME).isIn());
        assertFalse(Clocking.out(TIME).isIn());
    }

    @Test
    void factoriesCreateEntriesAndExits() {
        assertEquals(new Clocking(TIME, ClockingType.IN), Clocking.in(TIME));
        assertEquals(new Clocking(TIME, ClockingType.OUT), Clocking.out(TIME));
    }
}
