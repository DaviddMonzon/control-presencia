package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.adminapp.architecture.model.Assignee;
import software.ulpgc.attendance.adminapp.architecture.model.CurrentSchedule;
import software.ulpgc.attendance.adminapp.architecture.model.Employee;

public record EmployeePanel(String code, String name, String department, String hiredOn, String schedule, String through, String leaving, String lastDay, String error) {
    public static EmployeePanel of(Employee employee, CurrentSchedule schedule, Holders holders, String lastDay, String error) {
        return new EmployeePanel(employee.code(), employee.name(), employee.department(), SpanishText.date(employee.hiredOn()), schedule == null ? "Sin horario" : schedule.name(),
                schedule == null ? "" : throughOf(schedule.assignment().assignee(), holders), employee.leftOn().map(SpanishText::date).orElse(""), lastDay, error);
    }

    private static String throughOf(Assignee assignee, Holders holders) {
        return assignee instanceof Assignee.Department ? holders.of(assignee) : "Asignación personal";
    }

    public static String errorOf(Employee employee, String lastDay) {
        if (lastDay.isEmpty()) return "Falta el último día.";
        return Form.date(lastDay).map(date -> date.isBefore(employee.hiredOn()) ? "La baja no puede ser anterior al alta (" + SpanishText.date(employee.hiredOn()) + ")." : "")
                .orElse("Esa fecha no existe.");
    }
}
