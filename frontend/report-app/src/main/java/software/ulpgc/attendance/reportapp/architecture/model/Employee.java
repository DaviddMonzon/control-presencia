package software.ulpgc.attendance.reportapp.architecture.model;

import java.time.LocalDate;
import java.util.Optional;

public record Employee(String code, String firstName, String lastName, String department, LocalDate hiredOn, Optional<LocalDate> leftOn) {
    public String name() {
        return firstName + " " + lastName;
    }

    public boolean isActiveOn(LocalDate date) {
        return !date.isBefore(hiredOn) && leftOn.map(last -> !date.isAfter(last)).orElse(true);
    }
}
