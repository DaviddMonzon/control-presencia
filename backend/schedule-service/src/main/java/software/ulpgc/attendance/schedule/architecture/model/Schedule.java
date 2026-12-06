package software.ulpgc.attendance.schedule.architecture.model;

import java.time.LocalDate;
import java.util.List;

public sealed interface Schedule permits ContinuousSchedule, SplitSchedule, RotatingSchedule {
    String name();

    List<ScheduledPeriod> periodsOn(LocalDate date);
}
