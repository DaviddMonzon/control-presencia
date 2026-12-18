package software.ulpgc.attendance.presenceservice.architecture.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

public record WorkedPeriod(LocalDateTime start, Optional<LocalDateTime> end) {
    public WorkedPeriod {
        if (start == null) throw new IllegalArgumentException("Missing start");
        if (end == null) throw new IllegalArgumentException("Missing end");
        if (end.filter(time -> !time.isAfter(start)).isPresent())
            throw new IllegalArgumentException("Period ends before it starts: " + start + " - " + end.get());
    }

    public boolean isOpen() {
        return end.isEmpty();
    }

    public boolean startsOn(LocalDate date) {
        return start.toLocalDate().equals(date);
    }

    public boolean overlaps(ScheduledPeriod period) {
        return start.isBefore(period.end()) && end.map(time -> time.isAfter(period.start())).orElse(true);
    }

    public Duration length() {
        return end.map(exit -> Duration.between(start, exit)).orElse(Duration.ZERO);
    }

    public Duration lengthUntil(LocalDateTime time) {
        LocalDateTime last = end.filter(exit -> exit.isBefore(time)).orElse(time);
        return last.isAfter(start) ? Duration.between(start, last) : Duration.ZERO;
    }
}
