package software.ulpgc.attendance.reportapp.architecture.model;

import java.time.LocalDateTime;

public record Incident(IncidentType type, LocalDateTime time) {
}
