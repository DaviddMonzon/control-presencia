package software.ulpgc.attendance.clockingapp.architecture.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ScheduledPeriod(LocalDateTime start, LocalDateTime end) {
    public boolean startsOn(LocalDate date) {
        return start.toLocalDate().equals(date);
    }

    public boolean overlaps(LocalDateTime from, LocalDateTime to) {
        return start.isBefore(to) && end.isAfter(from);
    }
}
