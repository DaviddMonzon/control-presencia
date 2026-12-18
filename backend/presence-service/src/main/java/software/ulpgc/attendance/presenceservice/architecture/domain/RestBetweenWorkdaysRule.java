package software.ulpgc.attendance.presenceservice.architecture.domain;

import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.presenceservice.architecture.model.WorkedPeriod;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.SHORT_REST;

public record RestBetweenWorkdaysRule(Duration minimum, List<WorkedPeriod> previous) implements IncidentRule {
    public RestBetweenWorkdaysRule {
        if (minimum == null || !minimum.isPositive()) throw new IllegalArgumentException("Invalid minimum rest");
        if (previous == null) throw new IllegalArgumentException("Missing previous workday");
    }

    @Override
    public List<Incident> of(List<ScheduledPeriod> scheduled, List<WorkedPeriod> worked) {
        return worked.stream().map(WorkedPeriod::start).min(Comparator.naturalOrder())
                .filter(entry -> lastExit().filter(exit -> Duration.between(exit, entry).compareTo(minimum) < 0).isPresent())
                .map(entry -> new Incident(SHORT_REST, entry)).stream().toList();
    }

    private Optional<LocalDateTime> lastExit() {
        return previous.stream().flatMap(period -> period.end().stream()).max(Comparator.naturalOrder());
    }
}
