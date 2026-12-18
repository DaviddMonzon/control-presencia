package software.ulpgc.attendance.presenceservice.architecture.domain;

import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.presenceservice.architecture.model.WorkedPeriod;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public record OrdinaryWork(List<ScheduledPeriod> scheduled, List<WorkedPeriod> worked) {
    public OrdinaryWork {
        if (scheduled == null) throw new IllegalArgumentException("Missing scheduled periods");
        if (worked == null) throw new IllegalArgumentException("Missing worked periods");
    }

    public List<WorkedPeriod> periods() {
        return worked.stream().filter(period -> !period.isOpen()).filter(this::isOutsideGuards)
                .sorted(Comparator.comparing(WorkedPeriod::start)).toList();
    }

    public Duration total() {
        return periods().stream().map(WorkedPeriod::length).reduce(Duration.ZERO, Duration::plus);
    }

    public Optional<LocalDateTime> lastExit() {
        return periods().stream().flatMap(period -> period.end().stream()).max(Comparator.naturalOrder());
    }

    private boolean isOutsideGuards(WorkedPeriod period) {
        return scheduled.stream().filter(ScheduledPeriod::onCall).noneMatch(period::overlaps);
    }
}
