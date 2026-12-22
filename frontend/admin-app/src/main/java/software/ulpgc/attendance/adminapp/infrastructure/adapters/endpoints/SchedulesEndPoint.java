package software.ulpgc.attendance.adminapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.adminapp.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.adminapp.architecture.usecases.RetrieveSchedulesInUseUseCase;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Form;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Query;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.SchedulesPage;

import java.time.DayOfWeek;
import java.time.LocalDate;

import static java.time.temporal.TemporalAdjusters.previousOrSame;

public class SchedulesEndPoint implements Handler {
    private static final int WEEK = 7;
    private final RetrieveSchedulesInUseUseCase useCase;
    private final EmployeeGateway employees;
    private final Site site;

    public SchedulesEndPoint(RetrieveSchedulesInUseUseCase useCase, EmployeeGateway employees, Site site) {
        this.useCase = useCase;
        this.employees = employees;
        this.site = site;
    }

    @Override
    public void handle(Context context) {
        Query query = Query.of(context).with("created", "");
        LocalDate monday = Form.date(query.get("date")).orElse(site.today()).with(previousOrSame(DayOfWeek.MONDAY));
        site.show(context, "schedules", SchedulesPage.of(useCase.execute(monday, monday.plusDays(WEEK - 1), site.today()), employees.all(), monday, site.today(), query));
    }
}
