package software.ulpgc.attendance.presenceservice.infrastructure.adapters.dtos;

import software.ulpgc.attendance.presenceservice.architecture.model.Incident;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static java.util.stream.Collectors.toMap;

public record IncidentDto(String type, String time) {
    public static IncidentDto from(Incident incident) {
        return new IncidentDto(incident.type().name(), incident.time().toString());
    }

    public static List<IncidentDto> allFrom(List<Incident> incidents) {
        return incidents.stream().map(IncidentDto::from).toList();
    }

    public static Map<String, List<IncidentDto>> byEmployee(Map<String, List<Incident>> incidents) {
        return incidents.entrySet().stream()
                .collect(toMap(Map.Entry::getKey, entry -> allFrom(entry.getValue()), (first, second) -> first, TreeMap::new));
    }
}
