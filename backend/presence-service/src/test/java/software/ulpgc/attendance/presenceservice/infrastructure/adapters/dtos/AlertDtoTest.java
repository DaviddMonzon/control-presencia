package software.ulpgc.attendance.presenceservice.infrastructure.adapters.dtos;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.presenceservice.architecture.model.Alert;
import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.IncidentType;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AlertDtoTest {
    private static final Alert LATE = new Alert("E-001", new Incident(IncidentType.LATE_ARRIVAL, LocalDateTime.of(2026, 1, 5, 8, 10)));

    @Test
    void carriesTheIdTheEmployeeAndTheIncident() {
        assertEquals(new AlertDto("a-1", "E-001", "LATE_ARRIVAL", "2026-01-05T08:10"), AlertDto.from(Map.entry("a-1", LATE)));
    }

    @Test
    void keepsTheOrderOfThePendingAlerts() {
        Map<String, Alert> alerts = new LinkedHashMap<>();
        alerts.put("b", LATE);
        alerts.put("a", LATE);
        assertEquals(List.of("b", "a"), AlertDto.allFrom(alerts).stream().map(AlertDto::id).toList());
    }
}
