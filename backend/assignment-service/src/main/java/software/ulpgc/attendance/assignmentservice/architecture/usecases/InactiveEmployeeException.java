package software.ulpgc.attendance.assignmentservice.architecture.usecases;

import java.time.LocalDate;

public class InactiveEmployeeException extends RuntimeException {
    public InactiveEmployeeException(String code, LocalDate date) {
        super("Employee not active on " + date + ": " + code);
    }
}
