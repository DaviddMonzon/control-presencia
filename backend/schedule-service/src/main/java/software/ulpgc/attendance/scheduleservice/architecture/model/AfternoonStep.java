package software.ulpgc.attendance.scheduleservice.architecture.model;

import java.time.DayOfWeek;
import java.util.Set;

public record AfternoonStep(String name, Set<DayOfWeek> days, TimeSlot morning) {
    public LengthStep<SplitSchedule> andAt(int hour, int minute) {
        return new SlotStep<>(afternoon -> new SplitSchedule(name, days, morning, afternoon)).at(hour, minute);
    }
}
