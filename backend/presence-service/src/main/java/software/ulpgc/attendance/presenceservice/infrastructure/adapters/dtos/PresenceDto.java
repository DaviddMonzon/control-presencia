package software.ulpgc.attendance.presenceservice.infrastructure.adapters.dtos;

import software.ulpgc.attendance.presenceservice.architecture.model.Presence;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static java.util.stream.Collectors.toMap;

public record PresenceDto(String date, String status, String scheduled, String worked, String overtime, String deviation,
                          List<IncidentDto> incidents) {
    public static PresenceDto from(Presence presence) {
        return new PresenceDto(presence.date().toString(), presence.status().name(), presence.scheduled().toString(),
                presence.worked().toString(), presence.overtime().toString(), presence.deviation().toString(), IncidentDto.allFrom(presence.incidents()));
    }

    public static List<PresenceDto> allFrom(List<Presence> presences) {
        return presences.stream().map(PresenceDto::from).toList();
    }

    public static Map<String, PresenceDto> byEmployee(Map<String, Presence> presences) {
        return presences.entrySet().stream()
                .collect(toMap(Map.Entry::getKey, entry -> from(entry.getValue()), (first, second) -> first, TreeMap::new));
    }
}
