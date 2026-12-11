package software.ulpgc.attendance.assignmentservice.architecture.usecases;

import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.ports.AssignmentStore;

import java.util.Map;

public class RetrieveAllAssignmentsUseCase {
    private final AssignmentStore store;

    public RetrieveAllAssignmentsUseCase(AssignmentStore store) {
        this.store = store;
    }

    public Map<String, Assignment> execute() {
        return store.all();
    }
}
