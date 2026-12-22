package software.ulpgc.attendance.reportapp.infrastructure.adapters.gateways;

import software.ulpgc.attendance.reportapp.architecture.model.Incident;
import software.ulpgc.attendance.reportapp.architecture.model.IncidentType;

import java.time.LocalDateTime;
import java.util.List;

record IncidentJson(String type, String time) {
    Incident toIncident() {
        return new Incident(IncidentType.valueOf(type), LocalDateTime.parse(time));
    }

    static List<Incident> all(List<IncidentJson> incidents) {
        return incidents.stream().map(IncidentJson::toIncident).toList();
    }
}
