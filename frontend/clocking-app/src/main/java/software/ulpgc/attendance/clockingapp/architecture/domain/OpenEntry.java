package software.ulpgc.attendance.clockingapp.architecture.domain;

import software.ulpgc.attendance.clockingapp.architecture.model.Clocking;
import software.ulpgc.attendance.clockingapp.architecture.model.ScheduledPeriod;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class OpenEntry {
    private static final Duration LONGEST_WORK = Duration.ofHours(12);
    private static final Duration EXIT_MARGIN = Duration.ofHours(4);
    private final List<Clocking> clockings;
    private final List<ScheduledPeriod> scheduled;

    public OpenEntry(List<Clocking> clockings, List<ScheduledPeriod> scheduled) {
        this.clockings = clockings;
        this.scheduled = scheduled;
    }

    public Optional<Clocking> at(LocalDateTime now) {
        return clockings.stream().max(Comparator.comparing(Clocking::time)).filter(Clocking::isIn)
                .filter(entry -> now.isBefore(lastExitOf(entry)));
    }

    private LocalDateTime lastExitOf(Clocking entry) {
        LocalDateTime unscheduled = entry.time().plus(LONGEST_WORK);
        return scheduled.stream().filter(period -> period.overlaps(entry.time(), unscheduled))
                .map(period -> period.end().plus(EXIT_MARGIN)).filter(unscheduled::isBefore)
                .min(Comparator.naturalOrder()).orElse(unscheduled);
    }
}
