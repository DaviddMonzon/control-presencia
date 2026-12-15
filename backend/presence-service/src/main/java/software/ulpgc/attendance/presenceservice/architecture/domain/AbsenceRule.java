package software.ulpgc.attendance.presenceservice.architecture.domain;

import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.presenceservice.architecture.model.WorkedPeriod;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.ABSENCE;

public record AbsenceRule(Duration tolerance, LocalDateTime now) implements IncidentRule {
    public AbsenceRule {
        if (tolerance == null || tolerance.isNegative()) throw new IllegalArgumentException("Invalid tolerance");
        if (now == null) throw new IllegalArgumentException("Missing current time");
    }

    @Override
    public List<Incident> of(List<ScheduledPeriod> scheduled, List<WorkedPeriod> worked) {
        return scheduled.stream().filter(period -> now.isAfter(period.start().plus(tolerance)))
                .filter(period -> worked.stream().noneMatch(each -> each.overlaps(period)))
                .map(period -> new Incident(ABSENCE, period.start())).toList();
    }
}
