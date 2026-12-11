package software.ulpgc.attendance.assignmentservice.architecture.model;

import java.time.LocalDate;

public class OverlappingAssignmentException extends RuntimeException {
    public OverlappingAssignmentException(LocalDate start) {
        super("New assignment must start after the current one, which starts on " + start);
    }
}
