package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.adminapp.architecture.model.CurrentSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.Employee;

import java.time.LocalDate;

public record EmployeeRow(String code, String name, String department, String hiredOn, String situation, boolean active, boolean selected, String schedule, String link) {
    public static EmployeeRow of(Employee employee, CurrentSchedule schedule, LocalDate today, Query query) {
        return new EmployeeRow(employee.code(), employee.name(), employee.department(), SpanishText.date(employee.hiredOn()), situationOf(employee, today),
                employee.isActiveOn(today), employee.code().equalsIgnoreCase(query.get("selected")), schedule == null ? "—" : schedule.name(), query.linkTo("selected", employee.code()));
    }

    private static String situationOf(Employee employee, LocalDate today) {
        if (employee.hiredOn().isAfter(today)) return "Alta pendiente";
        return employee.leftOn().map(left -> (left.isBefore(today) ? "Baja " : "Hasta el ") + SpanishText.date(left)).orElse("Activo");
    }
}
