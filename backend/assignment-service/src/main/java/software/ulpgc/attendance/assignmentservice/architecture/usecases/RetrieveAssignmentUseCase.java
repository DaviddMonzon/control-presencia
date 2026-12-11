package software.ulpgc.attendance.assignmentservice.architecture.usecases;

import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.ports.AssignmentStore;

public class RetrieveAssignmentUseCase {
    private final AssignmentStore store;

    public RetrieveAssignmentUseCase(AssignmentStore store) {
        this.store = store;
    }

    public Assignment execute(String id) {
        return store.load(id).orElseThrow(() -> new AssignmentNotFoundException(id));
    }
}
