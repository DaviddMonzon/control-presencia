package software.ulpgc.attendance.clockingapp.architecture.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Clocking(LocalDateTime time, ClockingType type) {
    public boolean isIn() {
        return type == ClockingType.IN;
    }

    public boolean isOn(LocalDate date) {
        return time.toLocalDate().equals(date);
    }
}
