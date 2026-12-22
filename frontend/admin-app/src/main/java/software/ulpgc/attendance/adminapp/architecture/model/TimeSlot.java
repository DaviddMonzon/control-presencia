package software.ulpgc.attendance.adminapp.architecture.model;

import java.time.Duration;
import java.time.LocalTime;

public record TimeSlot(LocalTime start, Duration length) {
    public boolean endsBefore(TimeSlot next) {
        return Duration.between(LocalTime.MIDNIGHT, start).plus(length).compareTo(Duration.between(LocalTime.MIDNIGHT, next.start)) < 0;
    }

    public LocalTime end() {
        return start.plus(length);
    }
}
