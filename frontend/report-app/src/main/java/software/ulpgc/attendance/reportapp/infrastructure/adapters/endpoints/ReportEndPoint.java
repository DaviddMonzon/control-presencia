package software.ulpgc.attendance.reportapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.reportapp.architecture.model.Employee;
import software.ulpgc.attendance.reportapp.architecture.model.EmployeeReport;
import software.ulpgc.attendance.reportapp.architecture.model.Presence;
import software.ulpgc.attendance.reportapp.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.reportapp.architecture.usecases.EmployeeNotFoundException;
import software.ulpgc.attendance.reportapp.architecture.usecases.RetrieveClockingsUseCase;
import software.ulpgc.attendance.reportapp.architecture.usecases.RetrieveReportUseCase;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.PeriodForm;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.Query;
import software.ulpgc.attendance.reportapp.infrastructure.adapters.pages.ReportPage;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class ReportEndPoint implements Handler {
    private final RetrieveReportUseCase reports;
    private final RetrieveClockingsUseCase clockings;
    private final EmployeeGateway employees;
    private final Site site;

    public ReportEndPoint(RetrieveReportUseCase reports, RetrieveClockingsUseCase clockings, EmployeeGateway employees, Site site) {
        this.reports = reports;
        this.clockings = clockings;
        this.employees = employees;
        this.site = site;
    }

    @Override
    public void handle(Context context) {
        Query query = Query.of(context);
        PeriodForm period = PeriodForm.of(query, site.today().withDayOfMonth(1), site.today());
        site.show(context, "report", pageOf(query, period, employees.all()));
    }

    private ReportPage pageOf(Query query, PeriodForm period, List<Employee> people) {
        String code = ReportPage.codeIn(query.get("employee"), people);
        if (code.isEmpty() || !period.isValid()) return ReportPage.empty(period, query.get("employee"), people, period.error());
        try {
            return pageOf(reports.execute(code, period.period()), query, period, people);
        } catch (EmployeeNotFoundException e) {
            return ReportPage.empty(period, code, people, "No se encuentra a «" + code + "». Elige una persona de la lista.");
        }
    }

    private ReportPage pageOf(EmployeeReport found, Query query, PeriodForm period, List<Employee> people) {
        LocalDate day = dayOf(query.get("day"), found.report().days(), period.period().to());
        return ReportPage.of(found, period, people, day, clockings.execute(found.employee().code(), day), query);
    }

    private static LocalDate dayOf(String requested, List<Presence> days, LocalDate fallback) {
        return days.stream().filter(day -> day.isAbout(requested)).map(Presence::date).findFirst()
                .or(() -> days.stream().filter(day -> day.worked().isPositive()).map(Presence::date).max(Comparator.naturalOrder())).orElse(fallback);
    }
}
