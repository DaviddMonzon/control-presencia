package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.adminapp.architecture.model.Assignee;
import software.ulpgc.attendance.adminapp.architecture.model.Assignment;
import software.ulpgc.attendance.adminapp.architecture.model.Employee;
import software.ulpgc.attendance.adminapp.architecture.model.ScheduleUse;

import java.time.LocalDate;
import java.util.List;

import static java.util.stream.Collectors.joining;

public class Holders {
    private static final int SHOWN = 2;
    private final List<Employee> employees;

    public Holders(List<Employee> employees) {
        this.employees = employees;
    }

    public String of(Assignee assignee) {
        return switch (assignee) {
            case Assignee.Department department -> "Departamento " + department.name();
            case Assignee.Person person -> employees.stream().filter(person::includes).findFirst().map(Employee::name).orElse(person.code());
        };
    }

    public String summaryOf(ScheduleUse use, LocalDate today) {
        List<Assignment> assignments = use.assignments();
        if (assignments.isEmpty()) return "Sin asignar";
        String names = assignments.stream().limit(SHOWN).map(assignment -> of(assignment.assignee())).collect(joining(", "));
        long people = employees.stream().filter(employee -> employee.isActiveOn(today)).filter(use::isFollowedBy).count();
        return names + (assignments.size() > SHOWN ? " y " + (assignments.size() - SHOWN) + " más" : "") + " · " + SpanishText.counted((int) people, "persona", "personas");
    }

    public boolean areIn(String department, List<Assignment> assignments) {
        return department.isEmpty() || employees.stream().filter(employee -> employee.department().equals(department)).anyMatch(employee -> isIncluded(employee, assignments));
    }

    private static boolean isIncluded(Employee employee, List<Assignment> assignments) {
        return assignments.stream().anyMatch(assignment -> assignment.assignee().includes(employee));
    }
}
