package software.ulpgc.attendance.assignmentservice.architecture.usecases;

import software.ulpgc.attendance.assignmentservice.architecture.model.Assignee;
import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.model.Department;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employee;
import software.ulpgc.attendance.assignmentservice.architecture.ports.AssignmentStore;
import software.ulpgc.attendance.assignmentservice.architecture.ports.EmployeeGateway;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

public class RetrieveApplicableAssignmentUseCase {
    private final AssignmentStore store;
    private final EmployeeGateway employees;

    public RetrieveApplicableAssignmentUseCase(AssignmentStore store, EmployeeGateway employees) {
        this.store = store;
        this.employees = employees;
    }

    public Assignment execute(String code, LocalDate date) {
        List<Assignment> assignments = Stream.<Assignee>of(new Employee(code), departmentOf(code))
                .flatMap(this::assignmentsOf).toList();
        if (assignments.isEmpty()) throw new ScheduleNotAssignedException(code);
        return assignments.stream().filter(assignment -> assignment.covers(date)).findFirst()
                .orElseThrow(() -> new DateOutsideAssignmentException(code, date));
    }

    private Department departmentOf(String code) {
        return new Department(employees.departmentOf(code).orElseThrow(() -> new EmployeeNotFoundException(code)));
    }

    private Stream<Assignment> assignmentsOf(Assignee assignee) {
        return store.all().values().stream().filter(assignment -> assignment.assignee().equals(assignee));
    }
}
