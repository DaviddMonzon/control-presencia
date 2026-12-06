package software.ulpgc.attendance.schedule.architecture.model;

import java.time.LocalDate;
import java.util.List;

public record OnCallSchedule(String name, Cycle cycle, TimeSlot slot) implements Schedule {
    public OnCallSchedule {
        if (name.isBlank()) throw new IllegalArgumentException("Missing name");
    }

    @Override
    public List<ScheduledPeriod> periodsOn(LocalDate date) {
        return cycle.startsOn(date) ? List.of(slot.on(date)) : List.of();
    }
}
