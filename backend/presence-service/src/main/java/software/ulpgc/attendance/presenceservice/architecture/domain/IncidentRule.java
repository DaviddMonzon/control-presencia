package software.ulpgc.attendance.presenceservice.architecture.domain;

import software.ulpgc.attendance.presenceservice.architecture.model.Incident;
import software.ulpgc.attendance.presenceservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.presenceservice.architecture.model.WorkedPeriod;

import java.util.List;

public interface IncidentRule {
    List<Incident> of(List<ScheduledPeriod> scheduled, List<WorkedPeriod> worked);
}
