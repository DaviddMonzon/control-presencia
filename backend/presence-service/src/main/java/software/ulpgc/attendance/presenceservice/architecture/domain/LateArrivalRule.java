package software.ulpgc.attendance.presenceservice.architecture.domain;

import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.presenceservice.architecture.model.WorkedPeriod;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.LATE_ARRIVAL;

public record LateArrivalRule(Duration tolerance, LocalDateTime now) implements IncidentRule {
    public LateArrivalRule {
        if (tolerance == null || tolerance.isNegative()) throw new IllegalArgumentException("Invalid tolerance");
        if (now == null) throw new IllegalArgumentException("Missing current time");
    }

    @Override
    public List<Incident> of(List<ScheduledPeriod> scheduled, List<WorkedPeriod> worked) {
        return scheduled.stream().filter(period -> now.isAfter(period.start().plus(tolerance)))
                .flatMap(period -> arrivalIn(period, worked)
                        .filter(arrival -> arrival.isAfter(period.start().plus(tolerance))).stream())
                .map(arrival -> new Incident(LATE_ARRIVAL, arrival)).toList();
    }

    private static Optional<LocalDateTime> arrivalIn(ScheduledPeriod period, List<WorkedPeriod> worked) {
        return worked.stream().filter(each -> each.overlaps(period)).map(WorkedPeriod::start).min(Comparator.naturalOrder());
    }
}
