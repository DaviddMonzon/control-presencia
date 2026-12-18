package software.ulpgc.attendance.presenceservice.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class AlertTest {
    private static final Incident LATE = new Incident(IncidentType.LATE_ARRIVAL, LocalDateTime.of(2026, 1, 5, 8, 10));

    @Test
    void employeeCodeIsStripped() {
        assertEquals("E-001", new Alert("  E-001 ", LATE).employee());
    }

    @Test
    void employeeAndIncidentAreRequired() {
        assertThrows(IllegalArgumentException.class, () -> new Alert(null, LATE));
        assertThrows(IllegalArgumentException.class, () -> new Alert(" ", LATE));
        assertThrows(IllegalArgumentException.class, () -> new Alert("E-001", null));
    }
}
