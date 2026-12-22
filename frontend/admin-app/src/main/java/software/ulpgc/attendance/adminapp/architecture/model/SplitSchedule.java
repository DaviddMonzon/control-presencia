package software.ulpgc.attendance.adminapp.architecture.model;

import java.time.DayOfWeek;
import java.util.Set;

public record SplitSchedule(String name, Set<DayOfWeek> days, TimeSlot first, TimeSlot second) implements Schedule {
}
