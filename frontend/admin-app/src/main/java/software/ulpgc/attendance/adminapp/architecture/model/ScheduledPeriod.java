package software.ulpgc.attendance.adminapp.architecture.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ScheduledPeriod(String label, LocalDateTime start, LocalDateTime end) {
    public boolean startsOn(LocalDate date) {
        return start.toLocalDate().equals(date);
    }

    public boolean covers(LocalDate date) {
        return start.isBefore(date.plusDays(1).atStartOfDay()) && end.isAfter(date.atStartOfDay());
    }
}
