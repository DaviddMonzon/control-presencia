package software.ulpgc.attendance.assignmentservice.architecture.usecases;

import java.time.LocalDate;

public class DateOutsideAssignmentException extends RuntimeException {
    public DateOutsideAssignmentException(String code, LocalDate date) {
        super("No assignment of employee " + code + " covers " + date);
    }
}
