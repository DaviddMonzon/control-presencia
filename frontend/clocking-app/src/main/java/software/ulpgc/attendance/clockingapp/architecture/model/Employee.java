package software.ulpgc.attendance.clockingapp.architecture.model;

import java.time.LocalDate;
import java.util.Optional;

public record Employee(String code, String name, String department, LocalDate hiredOn, Optional<LocalDate> leftOn) {
    public boolean isActiveOn(LocalDate date) {
        return !date.isBefore(hiredOn) && leftOn.map(last -> !date.isAfter(last)).orElse(true);
    }
}
