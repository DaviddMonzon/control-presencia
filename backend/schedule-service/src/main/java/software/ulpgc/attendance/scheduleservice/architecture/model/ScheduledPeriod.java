package software.ulpgc.attendance.scheduleservice.architecture.model;

import java.time.LocalDateTime;

public record ScheduledPeriod(String label, LocalDateTime start, LocalDateTime end, boolean onCall) {
    public ScheduledPeriod {
        if (label == null || label.isBlank()) throw new IllegalArgumentException("Missing label");
        if (start == null) throw new IllegalArgumentException("Missing start");
        if (end == null) throw new IllegalArgumentException("Missing end");
        if (!end.isAfter(start)) throw new IllegalArgumentException("End not after start: " + start + " - " + end);
    }

    public ScheduledPeriod(String label, LocalDateTime start, LocalDateTime end) {
        this(label, start, end, false);
    }

    public ScheduledPeriod asOnCall() {
        return new ScheduledPeriod(label, start, end, true);
    }
}
