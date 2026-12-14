package software.ulpgc.attendance.presenceservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.IncidentType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IncidentDtoTest {
    private static final Incident LATE = new Incident(IncidentType.LATE_ARRIVAL, LocalDateTime.of(2026, 12, 14, 8, 10));

    @Test
    void writesTheTypeAndTheIsoTime() {
        assertEquals(new IncidentDto("LATE_ARRIVAL", "2026-12-14T08:10"), IncidentDto.from(LATE));
    }

    @Test
    void groupsTheIncidentsByEmployeeInOrder() {
        Map<String, List<IncidentDto>> dtos = IncidentDto.byEmployee(Map.of("E-002", List.of(LATE), "E-001", List.of()));
        assertEquals(List.of("E-001", "E-002"), List.copyOf(dtos.keySet()));
        assertEquals(List.of(IncidentDto.from(LATE)), dtos.get("E-002"));
    }
}
