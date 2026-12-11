package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.dtos;

import software.ulpgc.attendance.assignmentservice.architecture.model.Assignee;
import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.model.Department;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employee;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static software.ulpgc.attendance.assignmentservice.infrastructure.adapters.dtos.Fields.date;
import static software.ulpgc.attendance.assignmentservice.infrastructure.adapters.dtos.Fields.required;

public record AssignmentDto(String id, String employee, String department, String scheduleId, String start, String end) {
    public static AssignmentDto from(String id, Assignment assignment) {
        return switch (assignment.assignee()) {
            case Employee employee -> dto(id, employee.code(), null, assignment);
            case Department department -> dto(id, null, department.name(), assignment);
        };
    }

    public static AssignmentDto from(Map.Entry<String, Assignment> entry) {
        return from(entry.getKey(), entry.getValue());
    }

    public static List<AssignmentDto> allFrom(Map<String, Assignment> assignments) {
        return assignments.entrySet().stream().map(AssignmentDto::from).toList();
    }

    public Assignment toAssignment() {
        return new Assignment(assignee(), required(scheduleId, "scheduleId"), date(start, "start"),
                Optional.ofNullable(end).filter(value -> !value.isBlank()).map(value -> date(value, "end")));
    }

    private Assignee assignee() {
        if ((employee == null) == (department == null))
            throw new IllegalArgumentException("Either employee or department is required");
        return employee != null ? new Employee(employee) : new Department(department);
    }

    private static AssignmentDto dto(String id, String employee, String department, Assignment assignment) {
        return new AssignmentDto(id, employee, department, assignment.scheduleId(), assignment.start().toString(),
                assignment.end().map(LocalDate::toString).orElse(null));
    }
}
