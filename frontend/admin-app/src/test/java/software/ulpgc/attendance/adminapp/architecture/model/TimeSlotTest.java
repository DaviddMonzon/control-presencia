package software.ulpgc.attendance.adminapp.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimeSlotTest {
    private static TimeSlot slot(int hour, int hours) {
        return new TimeSlot(LocalTime.of(hour, 0), Duration.ofHours(hours));
    }

    @Test
    void lunchEndsBeforeDinner() {
        assertTrue(slot(12, 4).endsBefore(slot(20, 4)));
        assertFalse(slot(12, 4).endsBefore(slot(16, 4)));
    }

    @Test
    void slotPastMidnightDoesNotEndBeforeTheMorning() {
        assertFalse(slot(22, 4).endsBefore(slot(8, 4)));
        assertEquals(LocalTime.of(2, 0), slot(22, 4).end());
    }
}
