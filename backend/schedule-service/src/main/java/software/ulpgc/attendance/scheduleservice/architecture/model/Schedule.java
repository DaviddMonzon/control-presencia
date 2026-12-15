package software.ulpgc.attendance.scheduleservice.architecture.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public sealed interface Schedule permits ContinuousSchedule, SplitSchedule, RotatingSchedule, OnCallSchedule {
    String name();

    List<ScheduledPeriod> periodsOn(LocalDate date);

    default List<ScheduledPeriod> periodsBetween(LocalDateTime from, LocalDateTime to) {
        if (from == null || to == null) throw new IllegalArgumentException("Missing range");
        if (!to.isAfter(from)) throw new IllegalArgumentException("End not after start: " + from + " - " + to);
        return from.toLocalDate().minusDays(1).datesUntil(to.toLocalDate().plusDays(1))
                .flatMap(date -> periodsOn(date).stream())
                .filter(period -> period.end().isAfter(from) && period.start().isBefore(to))
                .toList();
    }
}
