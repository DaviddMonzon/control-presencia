package software.ulpgc.attendance.scheduleservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;

class HolidayTest {
    @Test
    void needsADate() {
        assertThrows(IllegalArgumentException.class, () -> new Holiday(null, "Christmas"));
    }

    @Test
    void needsAName() {
        assertThrows(IllegalArgumentException.class, () -> new Holiday(LocalDate.of(2026, 12, 25), null));
        assertThrows(IllegalArgumentException.class, () -> new Holiday(LocalDate.of(2026, 12, 25), " "));
    }
}
