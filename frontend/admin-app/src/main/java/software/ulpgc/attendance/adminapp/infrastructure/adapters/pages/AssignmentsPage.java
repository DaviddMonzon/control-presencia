package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.adminapp.architecture.model.Assignment;
import software.ulpgc.attendance.adminapp.architecture.model.Employee;
import software.ulpgc.attendance.adminapp.architecture.model.RegisteredSchedule;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toMap;

public record AssignmentsPage(int total, String text, List<Choice> departments, String count, List<AssignmentRow> rows, Pager pager,
                              AssignmentForm form, List<String> people, List<Choice> targets, List<Choice> schedules, Map<String, String> errors) {
    public static AssignmentsPage of(List<Assignment> assignments, List<Employee> employees, List<RegisteredSchedule> schedules, AssignmentForm form, Map<String, String> errors, Query query) {
        Holders holders = new Holders(employees);
        Map<String, String> names = schedules.stream().collect(toMap(RegisteredSchedule::id, RegisteredSchedule::name));
        List<AssignmentRow> rows = assignments.stream().filter(assignment -> holders.areIn(query.get("department"), List.of(assignment)))
                .sorted(Comparator.comparing(Assignment::start).reversed()).map(assignment -> AssignmentRow.of(assignment, holders, names)).filter(row -> row.contains(query.get("text"))).toList();
        Page<AssignmentRow> page = Page.of(rows, query.page());
        return new AssignmentsPage(assignments.size(), query.get("text"), Departments.of(employees, query.get("department")), SpanishText.counted(rows.size(), "asignación", "asignaciones"),
                page.items(), Pager.of(page, query), form, employees.stream().map(employee -> employee.name() + " · " + employee.code()).toList(), Departments.of(employees, form.department()),
                schedules.stream().sorted(Comparator.comparing(RegisteredSchedule::name)).map(schedule -> new Choice(schedule.id(), schedule.name(), schedule.id().equals(form.schedule()))).toList(), errors);
    }
}
