package software.ulpgc.attendance.assignmentservice.architecture.usecases;

import software.ulpgc.attendance.assignmentservice.architecture.model.Assignee;
import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.model.Department;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employee;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employment;
import software.ulpgc.attendance.assignmentservice.architecture.ports.AssignmentStore;
import software.ulpgc.attendance.assignmentservice.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.assignmentservice.architecture.ports.ScheduleGateway;

import java.util.UUID;

public class AssignScheduleUseCase {
    private final AssignmentStore store;
    private final EmployeeGateway employees;
    private final ScheduleGateway schedules;

    public AssignScheduleUseCase(AssignmentStore store, EmployeeGateway employees, ScheduleGateway schedules) {
        this.store = store;
        this.employees = employees;
        this.schedules = schedules;
    }

    public String execute(Assignment assignment) {
        Assignee assignee = assigneeOf(assignment);
        if (!schedules.exists(assignment.scheduleId())) throw new ScheduleNotFoundException(assignment.scheduleId());
        String id = UUID.randomUUID().toString();
        store.save(id, assignment.to(assignee));
        return id;
    }

    private Assignee assigneeOf(Assignment assignment) {
        return switch (assignment.assignee()) {
            case Employee(String code) -> new Employee(employmentOf(code).employee());
            case Department department -> department;
        };
    }

    private Employment employmentOf(String code) {
        return employees.employmentOf(code).orElseThrow(() -> new EmployeeNotFoundException(code));
    }
}
