package software.ulpgc.attendance.presenceservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class IncidentTest {
    private static final LocalDateTime TIME = LocalDateTime.of(2026, 12, 14, 8, 10);

    @Test
    void needsATypeAndATime() {
        assertThrows(IllegalArgumentException.class, () -> new Incident(null, TIME));
        assertThrows(IllegalArgumentException.class, () -> new Incident(IncidentType.ABSENCE, null));
    }

    @Test
    void knowsItsType() {
        assertTrue(new Incident(IncidentType.LATE_ARRIVAL, TIME).is(IncidentType.LATE_ARRIVAL));
        assertFalse(new Incident(IncidentType.LATE_ARRIVAL, TIME).is(IncidentType.ABSENCE));
    }
}
