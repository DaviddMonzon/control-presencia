package software.ulpgc.attendance.presenceservice.architecture.domain;

import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.presenceservice.architecture.model.WorkedPeriod;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public record IncidentRules(Duration tolerance, LocalDateTime now) {
    public IncidentRules {
        if (tolerance == null || tolerance.isNegative()) throw new IllegalArgumentException("Invalid tolerance");
        if (now == null) throw new IllegalArgumentException("Missing current time");
    }

    public List<Incident> of(List<ScheduledPeriod> scheduled, List<WorkedPeriod> worked) {
        return rules().stream().flatMap(rule -> rule.of(scheduled, worked).stream())
                .sorted(Comparator.comparing(Incident::time)).toList();
    }

    private List<IncidentRule> rules() {
        return List.of(new AbsenceRule(tolerance, now), new LateArrivalRule(tolerance, now), new EarlyDepartureRule(tolerance, now),
                new UnscheduledWorkRule(), new MissingExitRule(tolerance, now));
    }
}
