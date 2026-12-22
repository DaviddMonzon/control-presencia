package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.reportapp.architecture.model.Alert;
import software.ulpgc.attendance.reportapp.architecture.model.Employee;
import software.ulpgc.attendance.reportapp.architecture.model.Incident;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toMap;

public record AlertLine(String id, String name, String detail) {
    public static List<AlertLine> of(List<Alert> alerts, List<Employee> employees, LocalDate today) {
        Map<String, String> names = employees.stream().collect(toMap(Employee::code, Employee::name));
        return alerts.stream().sorted(Comparator.comparing((Alert alert) -> alert.incident().time()).reversed())
                .map(alert -> new AlertLine(alert.id(), names.getOrDefault(alert.employee(), alert.employee()), detailOf(alert.incident(), today))).toList();
    }

    private static String detailOf(Incident incident, LocalDate today) {
        String pattern = incident.time().toLocalDate().equals(today) ? "HH:mm" : "EEE d, HH:mm";
        return SpanishText.of(incident.type()) + " · " + SpanishText.date(incident.time(), pattern);
    }
}
