package software.ulpgc.attendance.presenceservice.architecture.domain;

import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.presenceservice.architecture.model.WorkedPeriod;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public record IncidentRules(Duration tolerance, LocalDateTime now, WorkingTimeLimits limits, List<WorkedPeriod> previous) {
    public IncidentRules {
        if (tolerance == null || tolerance.isNegative()) throw new IllegalArgumentException("Invalid tolerance");
        if (now == null) throw new IllegalArgumentException("Missing current time");
        if (limits == null) throw new IllegalArgumentException("Missing working time limits");
        if (previous == null) throw new IllegalArgumentException("Missing previous workday");
    }

    public List<Incident> of(List<ScheduledPeriod> scheduled, List<WorkedPeriod> worked) {
        return rules().stream().flatMap(rule -> rule.of(scheduled, worked).stream())
                .sorted(Comparator.comparing(Incident::time)).toList();
    }

    private List<IncidentRule> rules() {
        return Stream.concat(Stream.of(new AbsenceRule(tolerance, now), new LateArrivalRule(tolerance, now),
                new EarlyDepartureRule(tolerance, now), new UnscheduledWorkRule(), new MissingExitRule(tolerance, now),
                new RestBetweenWorkdaysRule(limits.minRest(), previous), new OvertimeRule(limits.maxDailyWork())), breakRule().stream()).toList();
    }

    private Optional<IncidentRule> breakRule() {
        return Optional.<IncidentRule>of(new WorkBreakRule(limits.breakAfter(), limits.minBreak())).filter(rule -> limits.clockedBreaks());
    }
}
