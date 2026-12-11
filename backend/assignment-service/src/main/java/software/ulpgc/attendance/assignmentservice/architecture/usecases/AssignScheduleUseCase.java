package software.ulpgc.attendance.assignmentservice.architecture.usecases;

import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.model.Employee;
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
        checkReferencesOf(assignment);
        String id = UUID.randomUUID().toString();
        store.save(id, assignment);
        return id;
    }

    private void checkReferencesOf(Assignment assignment) {
        if (assignment.assignee() instanceof Employee employee && employees.departmentOf(employee.code()).isEmpty())
            throw new EmployeeNotFoundException(employee.code());
        if (!schedules.exists(assignment.scheduleId())) throw new ScheduleNotFoundException(assignment.scheduleId());
    }
}
