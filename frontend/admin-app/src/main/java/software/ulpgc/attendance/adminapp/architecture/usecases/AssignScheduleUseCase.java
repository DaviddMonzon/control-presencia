package software.ulpgc.attendance.adminapp.architecture.usecases;

import software.ulpgc.attendance.adminapp.architecture.model.Assignment;
import software.ulpgc.attendance.adminapp.architecture.ports.AssignmentGateway;

public class AssignScheduleUseCase {
    private final AssignmentGateway assignments;

    public AssignScheduleUseCase(AssignmentGateway assignments) {
        this.assignments = assignments;
    }

    public void execute(Assignment assignment) {
        assignments.create(assignment);
    }
}
