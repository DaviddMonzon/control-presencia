package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.adminapp.architecture.model.Assignee;
import software.ulpgc.attendance.adminapp.architecture.model.Assignment;
import software.ulpgc.attendance.adminapp.architecture.model.Employee;
import software.ulpgc.attendance.adminapp.architecture.model.EmployeeFilter;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record AssignmentForm(boolean toDepartment, String person, String department, String schedule, String start, String end) {
    public static AssignmentForm to(String schedule, LocalDate today) {
        return new AssignmentForm(false, "", "", schedule, today.toString(), "");
    }

    public static AssignmentForm of(Form form, List<Employee> employees) {
        return new AssignmentForm(form.get("target").equals("department"), personIn(form.get("person"), employees), form.get("department"), form.get("schedule"), form.get("start"), form.get("end"));
    }

    private static String personIn(String text, List<Employee> employees) {
        List<Employee> named = employees.stream().filter(employee -> EmployeeFilter.simplified(employee.name()).equals(EmployeeFilter.simplified(text))).toList();
        return named.size() == 1 ? named.getFirst().code() : text;
    }

    public Map<String, String> validate() {
        return new Errors().check(!(toDepartment ? department : person).isEmpty(), "assignee", toDepartment ? "Elige un departamento." : "Elige una persona.")
                .check(!schedule.isEmpty(), "schedule", "Elige un horario.")
                .checkDate(start, "dates", "Falta la fecha de inicio.")
                .check(end.isEmpty() || Form.date(end).isPresent(), "dates", "Esa fecha no existe.")
                .check(!isReversed(), "dates", "La fecha final es anterior a la inicial.").all();
    }

    public String code() {
        return person.substring(person.lastIndexOf('·') + 1).strip();
    }

    public Assignment toAssignment() {
        return new Assignment(toDepartment ? new Assignee.Department(department) : new Assignee.Person(code()), schedule, LocalDate.parse(start), Form.date(end));
    }

    private boolean isReversed() {
        return Form.date(start).flatMap(first -> Form.date(end).map(last -> last.isBefore(first))).orElse(false);
    }
}
