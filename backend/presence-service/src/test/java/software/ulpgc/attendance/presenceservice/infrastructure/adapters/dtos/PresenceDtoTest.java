package software.ulpgc.attendance.presenceservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.presenceservice.architecture.model.*;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PresenceDtoTest {
    static final LocalDate DAY = LocalDate.of(2026, 12, 14);
    static final Incident LATE = new Incident(IncidentType.LATE_ARRIVAL, DAY.atTime(8, 10));
    static final Presence PRESENCE = new Presence(DAY, PresenceStatus.LATE, Duration.ofHours(7), Duration.ofMinutes(410), Duration.ZERO, List.of(LATE));

    @Test
    void writesTimesInIso8601WithANegativeDeviation() {
        assertEquals(new PresenceDto("2026-12-14", "LATE", "PT7H", "PT6H50M", "PT0S", "PT-10M", List.of(IncidentDto.from(LATE))),
                PresenceDto.from(PRESENCE));
    }

    @Test
    void keysThePresencesByEmployee() {
        assertEquals(Map.of("E-001", PresenceDto.from(PRESENCE)), PresenceDto.byEmployee(Map.of("E-001", PRESENCE)));
    }

    @Test
    void writesTheOvertimeInIso8601() {
        Presence longDay = new Presence(DAY, PresenceStatus.INCIDENT, Duration.ofHours(7), Duration.ofHours(11), Duration.ofHours(2), List.of());
        assertEquals("PT2H", PresenceDto.from(longDay).overtime());
    }
}
