package software.ulpgc.attendance.scheduleservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ShiftTest {
    private static final TimeSlot NIGHT = TimeSlot.at(23, 0).lasting(Duration.ofHours(8));

    @Test
    void keepsItsNameAndSlot() {
        Shift shift = new Shift("Night", NIGHT);
        assertEquals("Night", shift.name());
        assertEquals(NIGHT, shift.slot());
    }

    @Test
    void rejectsAnEmptyName() {
        assertThrows(IllegalArgumentException.class, () -> new Shift("", NIGHT));
    }

    @Test
    void rejectsABlankName() {
        assertThrows(IllegalArgumentException.class, () -> new Shift("   ", NIGHT));
    }

    @Test
    void rejectsAMissingName() {
        assertThrows(IllegalArgumentException.class, () -> new Shift(null, NIGHT));
    }

    @Test
    void rejectsAMissingSlot() {
        assertThrows(IllegalArgumentException.class, () -> new Shift("Night", null));
    }
}
