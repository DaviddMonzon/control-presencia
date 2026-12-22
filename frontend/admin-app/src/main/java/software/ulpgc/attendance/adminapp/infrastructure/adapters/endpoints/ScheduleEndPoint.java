package software.ulpgc.attendance.adminapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.adminapp.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.adminapp.architecture.usecases.RetrieveSchedulesInUseUseCase;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Form;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Period;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Query;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.SchedulePage;

import java.time.DayOfWeek;
import java.time.LocalDate;

import static java.time.temporal.TemporalAdjusters.previousOrSame;

public class ScheduleEndPoint implements Handler {
    private static final int TWO_WEEKS = 14;
    private final RetrieveSchedulesInUseUseCase useCase;
    private final EmployeeGateway employees;
    private final Site site;

    public ScheduleEndPoint(RetrieveSchedulesInUseUseCase useCase, EmployeeGateway employees, Site site) {
        this.useCase = useCase;
        this.employees = employees;
        this.site = site;
    }

    @Override
    public void handle(Context context) {
        Query query = Query.of(context);
        LocalDate monday = site.today().with(previousOrSame(DayOfWeek.MONDAY));
        LocalDate from = Form.date(query.get("from")).orElse(monday);
        Period requested = new Period(from, Form.date(query.get("to")).orElse(from.plusDays(TWO_WEEKS - 1)));
        Period shown = requested.error().isEmpty() ? requested : new Period(from, from.plusDays(TWO_WEEKS - 1));
        site.show(context, "schedule", SchedulePage.of(useCase.execute(context.pathParam("id"), shown.from(), shown.to(), site.today()), employees.all(), shown, site.today(), requested.error()));
    }
}
