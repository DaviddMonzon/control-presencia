package software.ulpgc.attendance.reportapp.architecture.model;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

public record Presence(LocalDate date, PresenceStatus status, Duration scheduled, Duration worked, Duration deviation, List<Incident> incidents) {
    public boolean is(PresenceStatus other) {
        return status == other;
    }

    public boolean isAbout(String moment) {
        return date.toString().equals(moment) || incidents.stream().anyMatch(incident -> incident.time().toString().equals(moment));
    }
}
