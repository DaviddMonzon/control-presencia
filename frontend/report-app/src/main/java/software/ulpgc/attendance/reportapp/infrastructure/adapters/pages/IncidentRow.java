package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.reportapp.architecture.model.EmployeeIncident;

import java.util.Map;

public record IncidentRow(String code, String name, String department, String type, String time, String link) {
    public static IncidentRow of(EmployeeIncident row, PeriodForm period) {
        Query report = new Query("/report", Map.of("employee", row.employee().code(), "from", period.from(), "to", period.to(), "day", row.incident().time().toLocalDate().toString()));
        return new IncidentRow(row.employee().code(), row.employee().name(), row.employee().department(), SpanishText.of(row.incident().type()),
                SpanishText.date(row.incident().time(), "EEE d, HH:mm"), report.toString());
    }
}
