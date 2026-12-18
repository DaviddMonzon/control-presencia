package software.ulpgc.attendance.presenceservice.architecture.domain;

import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.presenceservice.architecture.model.WorkedPeriod;

import java.time.Duration;
import java.util.List;

import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.OVERTIME;

public record OvertimeRule(Duration maximum) implements IncidentRule {
    public OvertimeRule {
        if (maximum == null || !maximum.isPositive()) throw new IllegalArgumentException("Invalid maximum daily work");
    }

    @Override
    public List<Incident> of(List<ScheduledPeriod> scheduled, List<WorkedPeriod> worked) {
        OrdinaryWork work = new OrdinaryWork(scheduled, worked);
        return work.lastExit().filter(exit -> excessOf(work).isPositive()).map(exit -> new Incident(OVERTIME, exit)).stream().toList();
    }

    public Duration excessOf(List<ScheduledPeriod> scheduled, List<WorkedPeriod> worked) {
        return excessOf(new OrdinaryWork(scheduled, worked));
    }

    private Duration excessOf(OrdinaryWork work) {
        return work.total().compareTo(maximum) > 0 ? work.total().minus(maximum) : Duration.ZERO;
    }
}
