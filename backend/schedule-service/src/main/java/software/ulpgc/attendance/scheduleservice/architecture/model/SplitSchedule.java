package software.ulpgc.attendance.scheduleservice.architecture.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static java.time.LocalDate.EPOCH;

public record SplitSchedule(String name, Set<DayOfWeek> days, TimeSlot morning, TimeSlot afternoon) implements Schedule {
    public SplitSchedule {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Missing name");
        name = name.strip();
        if (days == null || days.isEmpty()) throw new IllegalArgumentException("Missing days");
        if (morning == null) throw new IllegalArgumentException("Missing morning");
        if (afternoon == null) throw new IllegalArgumentException("Missing afternoon");
        if (!morning.on(EPOCH, "Morning").end().isBefore(afternoon.on(EPOCH, "Afternoon").start()))
            throw new IllegalArgumentException("No break between the morning ending at " + morning.on(EPOCH, "Morning").end().toLocalTime() + " and the afternoon starting at " + afternoon.start());
        days = Set.copyOf(days);
    }

    @Override
    public List<ScheduledPeriod> periodsOn(LocalDate date) {
        return days.contains(date.getDayOfWeek()) ? List.of(morning.on(date, "Morning"), afternoon.on(date, "Afternoon")) : List.of();
    }
}
