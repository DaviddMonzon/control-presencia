package software.ulpgc.attendance.adminapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.HttpStatus;
import software.ulpgc.attendance.adminapp.architecture.ports.RefusedException;
import software.ulpgc.attendance.adminapp.architecture.usecases.CreateScheduleUseCase;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Form;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.NewSchedulePage;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Query;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.RefusalText;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.ScheduleForm;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.ScheduleType;

import java.util.List;
import java.util.Map;

public class CreateScheduleEndPoint implements Handler {
    private final CreateScheduleUseCase useCase;
    private final Site site;

    public CreateScheduleEndPoint(CreateScheduleUseCase useCase, Site site) {
        this.useCase = useCase;
        this.site = site;
    }

    @Override
    public void handle(Context context) {
        Form values = new Form(context.formParamMap());
        ScheduleForm form = ScheduleForm.of(values);
        String action = values.get("action");
        if (action.isEmpty() || action.equals("create")) create(context, form);
        else show(context, changed(form, action), Map.of());
    }

    private void create(Context context, ScheduleForm form) {
        Map<String, String> errors = form.validate().isEmpty() ? refusalOf(form) : form.validate();
        if (errors.isEmpty()) context.redirect(new Query("/schedules", Map.of("created", form.name())).toString(), HttpStatus.SEE_OTHER);
        else show(context.status(400), form, errors);
    }

    private Map<String, String> refusalOf(ScheduleForm form) {
        try {
            useCase.execute(form.toSchedule());
            return Map.of();
        } catch (RefusedException e) {
            return Map.of("name", new RefusalText(List.of()).of(e.refusal(), form.name()));
        }
    }

    private static ScheduleForm changed(ScheduleForm form, String action) {
        if (action.equals("add-shift") || action.equals("add-off")) return form.withDay(action.equals("add-off"));
        if (action.matches("remove-\\d{1,4}")) return form.withoutDay(Integer.parseInt(action.substring("remove-".length())));
        return form.with(ScheduleType.of(action));
    }

    private void show(Context context, ScheduleForm form, Map<String, String> errors) {
        site.show(context, "new-schedule", NewSchedulePage.of(form, errors));
    }
}
