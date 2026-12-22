package software.ulpgc.attendance.adminapp.architecture.model;

import java.util.List;

public record ScheduleUse(RegisteredSchedule schedule, List<ScheduledPeriod> periods, List<Assignment> assignments) {
}
