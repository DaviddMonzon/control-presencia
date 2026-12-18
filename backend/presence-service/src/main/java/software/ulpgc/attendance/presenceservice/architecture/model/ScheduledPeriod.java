package software.ulpgc.attendance.presenceservice.architecture.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ScheduledPeriod(LocalDateTime start, LocalDateTime end, boolean onCall) {
    public ScheduledPeriod {
        if (start == null) throw new IllegalArgumentException("Missing start");
        if (end == null) throw new IllegalArgumentException("Missing end");
        if (!end.isAfter(start)) throw new IllegalArgumentException("Period ends before it starts: " + start + " - " + end);
    }

    public ScheduledPeriod(LocalDateTime start, LocalDateTime end) {
        this(start, end, false);
    }

    public boolean startsOn(LocalDate date) {
        return start.toLocalDate().equals(date);
    }

    public Duration lengthUntil(LocalDateTime time) {
        return time.isAfter(start) ? Duration.between(start, end.isBefore(time) ? end : time) : Duration.ZERO;
    }
}
