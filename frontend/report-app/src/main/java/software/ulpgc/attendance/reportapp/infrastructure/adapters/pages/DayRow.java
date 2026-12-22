package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.reportapp.architecture.model.EmployeePresence;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record DayRow(String code, String name, String department, String schedule, String link, PresenceCells cells) {
    public static List<DayRow> of(List<EmployeePresence> rows, Map<String, String> schedules, LocalDate date) {
        Duration scale = Bar.scaleOf(rows.stream().map(EmployeePresence::presence).toList());
        return rows.stream().map(row -> of(row, schedules.getOrDefault(row.employee().code(), ""), date, scale)).toList();
    }

    private static DayRow of(EmployeePresence row, String schedule, LocalDate date, Duration scale) {
        Query report = new Query("/report", Map.of("employee", row.employee().code(), "from", date.withDayOfMonth(1).toString(), "to", date.toString()));
        return new DayRow(row.employee().code(), row.employee().name(), row.employee().department(), schedule, report.toString(), PresenceCells.of(row.presence(), scale));
    }
}
