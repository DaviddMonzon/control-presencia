package software.ulpgc.attendance.presenceservice.architecture.domain;

import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.presenceservice.architecture.model.WorkedPeriod;

import java.util.List;

import static software.ulpgc.attendance.presenceservice.architecture.model.IncidentType.UNSCHEDULED_WORK;

public record UnscheduledWorkRule() implements IncidentRule {
    @Override
    public List<Incident> of(List<ScheduledPeriod> scheduled, List<WorkedPeriod> worked) {
        return worked.stream().filter(period -> scheduled.stream().noneMatch(period::overlaps))
                .map(period -> new Incident(UNSCHEDULED_WORK, period.start())).toList();
    }
}
