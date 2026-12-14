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
    static final Presence PRESENCE = new Presence(DAY, PresenceStatus.LATE, Duration.ofHours(7), Duration.ofMinutes(410), List.of(LATE));

    @Test
    void writesTimesInIso8601WithANegativeDeviation() {
        assertEquals(new PresenceDto("2026-12-14", "LATE", "PT7H", "PT6H50M", "PT-10M", List.of(IncidentDto.from(LATE))),
                PresenceDto.from(PRESENCE));
    }

    @Test
    void keysThePresencesByEmployee() {
        assertEquals(Map.of("E-001", PresenceDto.from(PRESENCE)), PresenceDto.byEmployee(Map.of("E-001", PRESENCE)));
    }
}
