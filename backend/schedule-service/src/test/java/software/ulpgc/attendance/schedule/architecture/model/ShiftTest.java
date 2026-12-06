package software.ulpgc.attendance.schedule.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ShiftTest {
    private static final TimeSlot NIGHT = new TimeSlot(LocalTime.of(23, 0), Duration.ofHours(8));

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
}
