package software.ulpgc.attendance.reportapp.infrastructure.adapters.pages;

import software.ulpgc.attendance.reportapp.architecture.model.EmployeeIncident;
import software.ulpgc.attendance.reportapp.architecture.model.Period;

import java.time.YearMonth;
import java.util.List;

public record IncidentsPage(PeriodForm period, String range, String error, FilterForm filter, String type, String count, List<IncidentRow> rows, Pager pager, List<TypeCount> types) {
    public static IncidentsPage of(PeriodForm period, FilterForm filter, List<EmployeeIncident> incidents, Query query) {
        List<EmployeeIncident> shown = incidents.stream().filter(row -> query.get("type").isEmpty() || row.incident().type().name().equals(query.get("type"))).toList();
        Page<EmployeeIncident> page = Page.of(shown, query.page());
        return new IncidentsPage(period, rangeOf(period), period.error(), filter, query.get("type"), shown.size() == 1 ? "1 incidencia" : shown.size() + " incidencias",
                page.items().stream().map(row -> IncidentRow.of(row, period)).toList(), Pager.of(page, query), TypeCount.of(incidents, query));
    }

    private static String rangeOf(PeriodForm form) {
        if (!form.isValid()) return "";
        Period period = form.period();
        String start = YearMonth.from(period.from()).equals(YearMonth.from(period.to())) ? "d" : "d MMM";
        return SpanishText.date(period.from(), start) + " – " + SpanishText.date(period.to(), "d MMM");
    }
}
