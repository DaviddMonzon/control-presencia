package software.ulpgc.attendance.adminapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.adminapp.architecture.model.Employee;
import software.ulpgc.attendance.adminapp.architecture.model.EmployeeFilter;
import software.ulpgc.attendance.adminapp.architecture.model.ScheduleUse;

import java.time.LocalDate;
import java.util.List;

public record SchedulesPage(int total, String week, String date, String previous, String next, String today, String text, List<Choice> departments, String count,
                            List<DayTrack> days, List<ScheduleRow> rows, boolean empty) {
    private static final int WEEK = 7;

    public static SchedulesPage of(List<ScheduleUse> uses, List<Employee> employees, LocalDate monday, LocalDate today, Query query) {
        List<LocalDate> dates = monday.datesUntil(monday.plusDays(WEEK)).toList();
        Holders holders = new Holders(employees);
        List<ScheduleRow> rows = uses.stream().filter(use -> EmployeeFilter.simplified(use.schedule().name()).contains(EmployeeFilter.simplified(query.get("text"))))
                .filter(use -> holders.areIn(query.get("department"), use.assignments())).map(use -> ScheduleRow.of(use, holders, dates, today)).toList();
        return new SchedulesPage(uses.size(), weekOf(monday), query.get("date"), linkTo(monday.minusDays(WEEK), query), linkTo(monday.plusDays(WEEK), query),
                dates.contains(today) ? "" : query.with("date", "").toString(), query.get("text"), Departments.of(employees, query.get("department")),
                SpanishText.counted(rows.size(), "horario", "horarios"), dates.stream().map(date -> DayTrack.of(date, today, List.of(), null)).toList(), rows, uses.isEmpty());
    }

    private static String linkTo(LocalDate monday, Query query) {
        return query.with("date", monday.toString()).toString();
    }

    private static String weekOf(LocalDate monday) {
        LocalDate sunday = monday.plusDays(WEEK - 1);
        String start = monday.getMonth() == sunday.getMonth() ? "d" : monday.getYear() == sunday.getYear() ? "d MMMM" : "d MMMM yyyy";
        return SpanishText.date(monday, start) + " – " + SpanishText.date(sunday, "d MMMM yyyy");
    }
}
