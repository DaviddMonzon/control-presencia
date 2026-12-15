package software.ulpgc.attendance.presenceservice.architecture.domain;

import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.presenceservice.architecture.model.WorkedPeriod;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.MISSING_EXIT;

public record MissingExitRule(Duration tolerance, LocalDateTime now) implements IncidentRule {
    private static final Duration LONGEST_PERIOD = Duration.ofHours(24);

    public MissingExitRule {
        if (tolerance == null || tolerance.isNegative()) throw new IllegalArgumentException("Invalid tolerance");
        if (now == null) throw new IllegalArgumentException("Missing current time");
    }

    @Override
    public List<Incident> of(List<ScheduledPeriod> scheduled, List<WorkedPeriod> worked) {
        return worked.stream().filter(WorkedPeriod::isOpen)
                .filter(period -> now.isAfter(expectedExitOf(period, scheduled).plus(tolerance)))
                .map(period -> new Incident(MISSING_EXIT, period.start())).toList();
    }

    private static LocalDateTime expectedExitOf(WorkedPeriod period, List<ScheduledPeriod> scheduled) {
        return scheduled.stream().filter(period::overlaps).map(ScheduledPeriod::end)
                .max(Comparator.naturalOrder()).orElse(period.start().plus(LONGEST_PERIOD));
    }
}
