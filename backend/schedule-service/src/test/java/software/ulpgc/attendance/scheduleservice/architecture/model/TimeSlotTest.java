package software.ulpgc.attendance.scheduleservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TimeSlotTest {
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

    @Test
    void placesTheSlotOnTheGivenDate() {
        ScheduledPeriod period = new TimeSlot(EIGHT, Duration.ofHours(7)).on(LocalDate.of(2026, 12, 7), "Shift");
        assertEquals(new ScheduledPeriod("Shift", LocalDateTime.of(2026, 12, 7, 8, 0), LocalDateTime.of(2026, 12, 7, 15, 0)), period);
    }

    @Test
    void crossesMidnightIntoTheNextDay() {
        ScheduledPeriod period = new TimeSlot(LocalTime.of(23, 0), Duration.ofHours(8)).on(LocalDate.of(2026, 12, 7), "Shift");
        assertEquals(LocalDateTime.of(2026, 12, 8, 7, 0), period.end());
    }

    @Test
    void aWholeDayEndsAtTheSameTimeTheNextDay() {
        ScheduledPeriod period = new TimeSlot(EIGHT, Duration.ofHours(24)).on(LocalDate.of(2026, 12, 7), "Shift");
        assertEquals(LocalDateTime.of(2026, 12, 8, 8, 0), period.end());
    }

    @Test
    void rejectsAMissingStart() {
        assertThrows(IllegalArgumentException.class, () -> new TimeSlot(null, Duration.ofHours(8)));
    }

    @Test
    void rejectsAMissingLength() {
        assertThrows(IllegalArgumentException.class, () -> new TimeSlot(EIGHT, null));
    }
}
