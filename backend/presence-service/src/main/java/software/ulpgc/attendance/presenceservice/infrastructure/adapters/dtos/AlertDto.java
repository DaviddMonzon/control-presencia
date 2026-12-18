package software.ulpgc.attendance.presenceservice.infrastructure.adapters.dtos;

import software.ulpgc.attendance.presenceservice.architecture.model.Alert;

import java.util.List;
import java.util.Map;

public record AlertDto(String id, String employee, String type, String time) {
    public static AlertDto from(Map.Entry<String, Alert> entry) {
        Alert alert = entry.getValue();
        return new AlertDto(entry.getKey(), alert.employee(), alert.incident().type().name(), alert.incident().time().toString());
    }

    public static List<AlertDto> allFrom(Map<String, Alert> alerts) {
        return alerts.entrySet().stream().map(AlertDto::from).toList();
    }
}
