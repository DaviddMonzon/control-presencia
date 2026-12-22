package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.adminapp.architecture.model.Employee;
import software.ulpgc.attendance.adminapp.architecture.model.Schedule;
import software.ulpgc.attendance.adminapp.architecture.model.ScheduleUse;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

public record SchedulePage(String name, String type, String description, String from, String to, String error, List<DayTrack> days, List<HolderLine> holders) {
    public static SchedulePage of(ScheduleUse use, List<Employee> employees, Period period, LocalDate today, String error) {
        Schedule schedule = use.schedule().schedule();
        Holders holders = new Holders(employees);
        return new SchedulePage(schedule.name(), ScheduleDescription.typeOf(schedule).toLowerCase(Locale.ROOT), ScheduleDescription.longOf(schedule),
                period.from().toString(), period.to().toString(), error,
                period.from().datesUntil(period.to().plusDays(1)).map(date -> DayTrack.of(date, today, use.periods(), schedule)).toList(),
                use.assignments().stream().map(assignment -> new HolderLine(holders.of(assignment.assignee()), SpanishText.date(assignment.start()))).toList());
    }
}
