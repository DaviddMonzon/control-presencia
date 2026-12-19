package software.ulpgc.attendance.scheduleservice.architecture.model;

import java.time.LocalDate;
import java.util.List;

public record OnCallSchedule(String name, Cycle cycle, TimeSlot slot) implements Schedule {
    public OnCallSchedule {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Missing name");
        name = name.strip();
        if (cycle == null) throw new IllegalArgumentException("Missing cycle");
        if (slot == null) throw new IllegalArgumentException("Missing slot");
    }

    @Override
    public List<ScheduledPeriod> periodsOn(LocalDate date) {
        return cycle.startsOn(date) ? List.of(slot.on(date, name).asOnCall()) : List.of();
    }
}
