package software.ulpgc.attendance.reportapp.infrastructure.adapters.gateways;

import software.ulpgc.attendance.reportapp.architecture.model.Presence;
import software.ulpgc.attendance.reportapp.architecture.model.PresenceStatus;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

record PresenceJson(String date, String status, String scheduled, String worked, String deviation, List<IncidentJson> incidents) {
    Presence toPresence() {
        return new Presence(LocalDate.parse(date), PresenceStatus.valueOf(status), Duration.parse(scheduled), Duration.parse(worked),
                Duration.parse(deviation), IncidentJson.all(incidents));
    }
}
