package software.ulpgc.attendance.adminapp.architecture.model;

import java.time.LocalDate;
import java.util.Optional;

public record Assignment(Assignee assignee, String scheduleId, LocalDate start, Optional<LocalDate> end) {
    public boolean isActiveOn(LocalDate date) {
        return !date.isBefore(start) && end.map(last -> !date.isAfter(last)).orElse(true);
    }

    public boolean isOf(RegisteredSchedule schedule) {
        return scheduleId.equals(schedule.id());
    }
}
