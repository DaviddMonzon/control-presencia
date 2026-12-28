package software.ulpgc.attendance.adminapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.HttpStatus;
import software.ulpgc.attendance.adminapp.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.adminapp.architecture.ports.RefusedException;
import software.ulpgc.attendance.adminapp.architecture.ports.ScheduleGateway;
import software.ulpgc.attendance.adminapp.architecture.usecases.CreateHolidayUseCase;
import software.ulpgc.attendance.adminapp.architecture.usecases.RetrieveSchedulesInUseUseCase;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Form;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.HolidayForm;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Period;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Query;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.RefusalText;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.SchedulePage;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static java.time.temporal.TemporalAdjusters.previousOrSame;

public class ScheduleEndPoint implements Handler {
    private static final int TWO_WEEKS = 14;
    private final RetrieveSchedulesInUseUseCase useCase;
    private final CreateHolidayUseCase creation;
    private final ScheduleGateway schedules;
    private final EmployeeGateway employees;
    private final Site site;

    public ScheduleEndPoint(RetrieveSchedulesInUseUseCase useCase, CreateHolidayUseCase creation, ScheduleGateway schedules, EmployeeGateway employees, Site site) {
        this.useCase = useCase;
        this.creation = creation;
        this.schedules = schedules;
        this.employees = employees;
        this.site = site;
    }

    @Override
    public void handle(Context context) {
        show(context, new HolidayForm("", ""), Map.of());
    }

    public void createHoliday(Context context) {
        HolidayForm form = HolidayForm.of(new Form(context.formParamMap()));
        Map<String, String> errors = form.validate().isEmpty() ? refusalOf(context.pathParam("id"), form) : form.validate();
        if (errors.isEmpty()) context.redirect(new Query("/schedules/" + context.pathParam("id"), Map.of("from", mondayOf(form.toHoliday().date()).toString())).toString(), HttpStatus.SEE_OTHER);
        else show(context.status(400), form, errors);
    }

    private Map<String, String> refusalOf(String id, HolidayForm form) {
        try {
            creation.execute(id, form.toHoliday());
            return Map.of();
        } catch (RefusedException e) {
            return Map.of("date", new RefusalText(List.of()).of(e.refusal(), form.date()));
        }
    }

    private static LocalDate mondayOf(LocalDate date) {
        return date.with(previousOrSame(DayOfWeek.MONDAY));
    }

    private void show(Context context, HolidayForm form, Map<String, String> errors) {
        String id = context.pathParam("id");
        Query query = Query.of(context);
        LocalDate from = Form.date(query.get("from")).orElse(mondayOf(site.today()));
        Period requested = new Period(from, Form.date(query.get("to")).orElse(from.plusDays(TWO_WEEKS - 1)));
        Period shown = requested.error().isEmpty() ? requested : new Period(from, from.plusDays(TWO_WEEKS - 1));
        site.show(context, "schedule", SchedulePage.of(useCase.execute(id, shown.from(), shown.to(), site.today()), employees.all(), shown, site.today(), requested.error(),
                schedules.holidaysOf(id), form, errors));
    }
}
