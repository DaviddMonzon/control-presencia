package software.ulpgc.attendance.reportapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.reportapp.architecture.model.Employee;
import software.ulpgc.attendance.reportapp.architecture.model.EmployeeFilter;
import software.ulpgc.attendance.reportapp.architecture.model.EmployeePresence;
import software.ulpgc.attendance.reportapp.architecture.ports.AlertGateway;
import software.ulpgc.attendance.reportapp.architecture.ports.BackendException;
import software.ulpgc.attendance.reportapp.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.reportapp.architecture.ports.ScheduleGateway;
import software.ulpgc.attendance.reportapp.architecture.usecases.RetrieveDayUseCase;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.AlertLine;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.AlertPanel;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.DayPage;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.DayRow;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.FilterForm;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.Page;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.Pager;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.PeriodForm;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.Query;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.SpanishText;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.StatusCount;

import java.time.LocalDate;
import java.util.List;

public class DayEndPoint implements Handler {
    private final RetrieveDayUseCase useCase;
    private final EmployeeGateway employees;
    private final AlertGateway alerts;
    private final ScheduleGateway schedules;
    private final Site site;

    public DayEndPoint(RetrieveDayUseCase useCase, EmployeeGateway employees, AlertGateway alerts, ScheduleGateway schedules, Site site) {
        this.useCase = useCase;
        this.employees = employees;
        this.alerts = alerts;
        this.schedules = schedules;
        this.site = site;
    }

    @Override
    public void handle(Context context) {
        Query query = Query.of(context);
        PeriodForm form = new PeriodForm(query.get("date", site.today().toString()), query.get("date", site.today().toString()), site.today());
        LocalDate date = form.isValid() ? form.period().from() : site.today();
        site.show(context, "day", pageOf(date, errorOf(form), form.isValid() ? query : query.with("date", "")));
    }

    private static String errorOf(PeriodForm form) {
        return form.isValid() || form.error().startsWith("Esa") ? form.error() : "Ese día aún no ha llegado.";
    }

    private DayPage pageOf(LocalDate date, String error, Query query) {
        List<Employee> everybody = employees.all();
        EmployeeFilter filter = FilterForm.filterOf(query);
        List<EmployeePresence> all = useCase.execute(date, filter);
        List<EmployeePresence> shown = all.stream().filter(row -> query.get("status").isEmpty() || row.presence().status().name().equals(query.get("status"))).toList();
        Page<EmployeePresence> page = Page.of(shown, query.page());
        boolean today = date.equals(site.today());
        return new DayPage(date.toString(), SpanishText.capitalized(SpanishText.date(date, "EEEE d")), SpanishText.date(date, "MMMM yyyy"),
                linkTo(date.minusDays(1), query), today ? "" : linkTo(date.plusDays(1), query), today ? "" : linkTo(site.today(), query), query.get("status"), error,
                StatusCount.of(all, query, today), FilterForm.of(filter, everybody), shown.size() == 1 ? "1 empleado" : shown.size() + " empleados",
                DayRow.of(page.items(), schedules.namesOf(page.items().stream().map(row -> row.employee().code()).toList(), date), date),
                Pager.of(page, query), alertsOf(everybody), query.toString());
    }

    private static String linkTo(LocalDate date, Query query) {
        return query.with("date", date.toString()).toString();
    }

    private AlertPanel alertsOf(List<Employee> everybody) {
        try {
            return AlertPanel.of(AlertLine.of(alerts.all(), everybody, site.today()));
        } catch (BackendException e) {
            return AlertPanel.unavailable();
        }
    }
}
