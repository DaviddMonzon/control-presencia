package software.ulpgc.attendance.scheduleservice.architecture.usecases;

import java.time.LocalDate;

public class HolidayAlreadyExistsException extends RuntimeException {
    public HolidayAlreadyExistsException(LocalDate date) {
        super("Holiday already exists: " + date);
    }
}
