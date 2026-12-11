package software.ulpgc.attendance.assignmentservice.architecture.usecases;

public class AssignmentNotFoundException extends RuntimeException {
    public AssignmentNotFoundException(String id) {
        super("Assignment not found: " + id);
    }
}
