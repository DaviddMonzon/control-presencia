package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.adminapp.architecture.model.Employee;
import software.ulpgc.attendance.adminapp.architecture.model.Holiday;
import software.ulpgc.attendance.adminapp.architecture.model.Schedule;
import software.ulpgc.attendance.adminapp.architecture.model.ScheduleUse;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public record SchedulePage(String id, String name, String type, String description, String from, String to, String error, List<DayTrack> days, List<HolderLine> holders,
                           List<HolidayLine> holidays, HolidayForm holiday, Map<String, String> errors) {
    public static SchedulePage of(ScheduleUse use, List<Employee> employees, Period period, LocalDate today, String error,
                                  List<Holiday> holidays, HolidayForm holiday, Map<String, String> errors) {
        Schedule schedule = use.schedule().schedule();
        Holders holders = new Holders(employees);
        return new SchedulePage(use.schedule().id(), schedule.name(), ScheduleDescription.typeOf(schedule).toLowerCase(Locale.ROOT), ScheduleDescription.longOf(schedule),
                period.from().toString(), period.to().toString(), error,
                period.from().datesUntil(period.to().plusDays(1)).map(date -> trackOf(date, DayTrack.of(date, today, use.periods(), schedule), holidays)).toList(),
                use.assignments().stream().map(assignment -> new HolderLine(holders.of(assignment.assignee()), SpanishText.date(assignment.start()))).toList(),
                holidays.stream().map(HolidayLine::of).toList(), holiday, errors);
    }

    public boolean adding() {
        return !errors.isEmpty();
    }

    private static DayTrack trackOf(LocalDate date, DayTrack track, List<Holiday> holidays) {
        return holidays.stream().filter(holiday -> holiday.date().equals(date)).findFirst().map(holiday -> track.onHoliday(holiday.name())).orElse(track);
    }
}
