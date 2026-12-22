package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.adminapp.architecture.model.Schedule;
import software.ulpgc.attendance.adminapp.architecture.model.ScheduleUse;

import java.time.LocalDate;
import java.util.List;

public record ScheduleRow(String id, String name, String type, String description, String holders, List<DayTrack> days) {
    public static ScheduleRow of(ScheduleUse use, Holders holders, List<LocalDate> dates, LocalDate today) {
        Schedule schedule = use.schedule().schedule();
        return new ScheduleRow(use.schedule().id(), schedule.name(), ScheduleDescription.typeOf(schedule), ScheduleDescription.shortOf(schedule),
                holders.summaryOf(use.assignments(), today), dates.stream().map(date -> DayTrack.of(date, today, use.periods(), schedule)).toList());
    }
}
