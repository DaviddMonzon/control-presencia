package software.ulpgc.attendance.adminapp.architecture.model;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public record ActiveAssignments(List<Assignment> assignments) {
    public ActiveAssignments {
        assignments = List.copyOf(assignments);
    }

    public List<Assignment> of(RegisteredSchedule schedule) {
        return assignments.stream().filter(assignment -> assignment.isOf(schedule)).toList();
    }

    public Optional<Assignment> applicableTo(Employee employee) {
        return latestFor(employee, Assignee.Person.class).or(() -> latestFor(employee, Assignee.Department.class));
    }

    private Optional<Assignment> latestFor(Employee employee, Class<? extends Assignee> type) {
        return assignments.reversed().stream().filter(assignment -> type.isInstance(assignment.assignee()) && assignment.assignee().includes(employee))
                .min(Comparator.comparing(Assignment::start).reversed());
    }
}
