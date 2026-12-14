package software.ulpgc.attendance.presenceservice.architecture.model;

import java.time.LocalDateTime;

public record Incident(IncidentType type, LocalDateTime time) {
    public Incident {
        if (type == null) throw new IllegalArgumentException("Missing type");
        if (time == null) throw new IllegalArgumentException("Missing time");
    }

    public boolean is(IncidentType type) {
        return this.type == type;
    }
}
