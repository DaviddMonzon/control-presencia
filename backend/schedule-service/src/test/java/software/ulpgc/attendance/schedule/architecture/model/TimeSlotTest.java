package software.ulpgc.attendance.schedule.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TimeSlotTest {
    private static final LocalTime EIGHT = LocalTime.of(8, 0);

    @Test
    void keepsItsStartAndLength() {
        TimeSlot slot = new TimeSlot(EIGHT, Duration.ofHours(7));
        assertEquals(EIGHT, slot.start());
        assertEquals(Duration.ofHours(7), slot.length());
    }

    @Test
    void acceptsTheShortestLength() {
        assertDoesNotThrow(() -> new TimeSlot(EIGHT, Duration.ofMinutes(1)));
    }

    @Test
    void acceptsAWholeDay() {
        assertDoesNotThrow(() -> new TimeSlot(EIGHT, Duration.ofHours(24)));
    }

    @Test
    void rejectsAZeroLength() {
        assertThrows(IllegalArgumentException.class, () -> new TimeSlot(EIGHT, Duration.ZERO));
    }

    @Test
    void rejectsANegativeLength() {
        assertThrows(IllegalArgumentException.class, () -> new TimeSlot(EIGHT, Duration.ofHours(-1)));
    }

    @Test
    void rejectsMoreThanAWholeDay() {
        assertThrows(IllegalArgumentException.class, () -> new TimeSlot(EIGHT, Duration.ofHours(24).plusMinutes(1)));
    }
}
