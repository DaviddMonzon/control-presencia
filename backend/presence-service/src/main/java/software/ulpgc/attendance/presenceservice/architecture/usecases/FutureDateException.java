package software.ulpgc.attendance.presenceservice.architecture.usecases;

import java.time.LocalDate;

public class FutureDateException extends RuntimeException {
    public FutureDateException(LocalDate date) {
        super("Date in the future: " + date);
    }
}
