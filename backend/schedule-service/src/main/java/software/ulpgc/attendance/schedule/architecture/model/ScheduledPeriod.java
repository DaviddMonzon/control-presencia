package software.ulpgc.attendance.schedule.architecture.model;

import java.time.LocalDateTime;

public record ScheduledPeriod(LocalDateTime start, LocalDateTime end) {
    public ScheduledPeriod {
        if (!end.isAfter(start)) throw new IllegalArgumentException("End not after start: " + start + " - " + end);
    }
}
