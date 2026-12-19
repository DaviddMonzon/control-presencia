package software.ulpgc.attendance.scheduleservice.architecture.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public record ContinuousSchedule(String name, Set<DayOfWeek> days, TimeSlot slot) implements Schedule {
    public ContinuousSchedule {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Missing name");
        name = name.strip();
        if (days == null || days.isEmpty()) throw new IllegalArgumentException("Missing days");
        if (slot == null) throw new IllegalArgumentException("Missing slot");
        days = Set.copyOf(days);
    }

    @Override
    public List<ScheduledPeriod> periodsOn(LocalDate date) {
        return days.contains(date.getDayOfWeek()) ? List.of(slot.on(date, name)) : List.of();
    }
}
