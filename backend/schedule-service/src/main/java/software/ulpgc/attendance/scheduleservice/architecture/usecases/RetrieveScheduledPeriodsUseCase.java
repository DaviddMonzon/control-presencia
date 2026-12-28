package software.ulpgc.attendance.scheduleservice.architecture.usecases;

import software.ulpgc.attendance.scheduleservice.architecture.model.Holiday;
import software.ulpgc.attendance.scheduleservice.architecture.model.ScheduledPeriod;
import software.ulpgc.attendance.scheduleservice.architecture.ports.HolidayStore;
import software.ulpgc.attendance.scheduleservice.architecture.ports.ScheduleStore;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static java.util.stream.Collectors.toSet;

public class RetrieveScheduledPeriodsUseCase {
    private static final Duration MAX_RANGE = Duration.ofDays(31);
    private final ScheduleStore schedules;
    private final HolidayStore holidays;

    public RetrieveScheduledPeriodsUseCase(ScheduleStore schedules, HolidayStore holidays) {
        this.schedules = schedules;
        this.holidays = holidays;
    }

    public List<ScheduledPeriod> execute(String id, LocalDateTime from, LocalDateTime to) {
        if (from != null && to != null && Duration.between(from, to).compareTo(MAX_RANGE) > 0)
            throw new IllegalArgumentException("Range longer than " + MAX_RANGE.toDays() + " days");
        List<ScheduledPeriod> periods = schedules.load(id).orElseThrow(() -> new ScheduleNotFoundException(id)).periodsBetween(from, to);
        Set<LocalDate> free = holidays.of(id).stream().map(Holiday::date).collect(toSet());
        return periods.stream().filter(period -> !free.contains(period.start().toLocalDate())).toList();
    }
}
