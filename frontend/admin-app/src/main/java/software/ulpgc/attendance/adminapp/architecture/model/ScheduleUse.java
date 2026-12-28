package software.ulpgc.attendance.adminapp.architecture.model;

import java.util.List;

public record ScheduleUse(RegisteredSchedule schedule, List<ScheduledPeriod> periods, ActiveAssignments active) {
    public List<Assignment> assignments() {
        return active.of(schedule);
    }

    public boolean isFollowedBy(Employee employee) {
        return active.applicableTo(employee).filter(assignment -> assignment.isOf(schedule)).isPresent();
    }
}
