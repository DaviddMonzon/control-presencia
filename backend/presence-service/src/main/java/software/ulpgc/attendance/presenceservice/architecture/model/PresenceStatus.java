package software.ulpgc.attendance.presenceservice.architecture.model;

import java.util.List;

import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.*;

public enum PresenceStatus {
    PENDING_EXIT, ABSENT, INCIDENT, LATE, PRESENT, DAY_OFF;

    public static PresenceStatus of(boolean scheduled, boolean worked, List<Incident> incidents) {
        if (any(incidents, MISSING_EXIT)) return PENDING_EXIT;
        if (!worked && all(incidents, ABSENCE)) return scheduled ? ABSENT : DAY_OFF;
        if (incidents.isEmpty()) return PRESENT;
        return all(incidents, LATE_ARRIVAL) ? LATE : INCIDENT;
    }

    private static boolean any(List<Incident> incidents, IncidentType type) {
        return incidents.stream().anyMatch(incident -> incident.is(type));
    }

    private static boolean all(List<Incident> incidents, IncidentType type) {
        return incidents.stream().allMatch(incident -> incident.is(type));
    }
}
