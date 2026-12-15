package software.ulpgc.attendance.presenceservice.architecture.domain;

import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.presenceservice.architecture.model.WorkedPeriod;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.EARLY_DEPARTURE;

public record EarlyDepartureRule(Duration tolerance, LocalDateTime now) implements IncidentRule {
    public EarlyDepartureRule {
        if (tolerance == null || tolerance.isNegative()) throw new IllegalArgumentException("Invalid tolerance");
        if (now == null) throw new IllegalArgumentException("Missing current time");
    }

    @Override
    public List<Incident> of(List<ScheduledPeriod> scheduled, List<WorkedPeriod> worked) {
        return scheduled.stream().filter(period -> now.isAfter(period.end()))
                .flatMap(period -> departureFrom(period, worked)
                        .filter(departure -> departure.isBefore(period.end().minus(tolerance))).stream())
                .map(departure -> new Incident(EARLY_DEPARTURE, departure)).toList();
    }

    private static Optional<LocalDateTime> departureFrom(ScheduledPeriod period, List<WorkedPeriod> worked) {
        return worked.stream().filter(each -> each.overlaps(period)).max(Comparator.comparing(WorkedPeriod::start))
                .flatMap(WorkedPeriod::end);
    }
}
