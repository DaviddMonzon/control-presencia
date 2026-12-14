package software.ulpgc.attendance.presenceservice.architecture.usecases;

import java.time.LocalDate;

public class ScheduleNotAssignedException extends RuntimeException {
    public ScheduleNotAssignedException(String code, LocalDate date) {
        super("No schedule assigned on " + date + ": " + code);
    }
}
