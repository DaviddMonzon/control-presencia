package software.ulpgc.attendance.adminapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.HttpStatus;
import software.ulpgc.attendance.adminapp.architecture.ports.AssignmentGateway;
import software.ulpgc.attendance.adminapp.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.adminapp.architecture.ports.Refusal;
import software.ulpgc.attendance.adminapp.architecture.ports.RefusedException;
import software.ulpgc.attendance.adminapp.architecture.ports.ScheduleGateway;
import software.ulpgc.attendance.adminapp.architecture.usecases.AssignScheduleUseCase;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.AssignmentForm;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.AssignmentsPage;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Form;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Holders;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Query;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.RefusalText;

import java.util.Map;

public class AssignmentsEndPoint implements Handler {
    private final AssignScheduleUseCase useCase;
    private final AssignmentGateway assignments;
    private final EmployeeGateway employees;
    private final ScheduleGateway schedules;
    private final Site site;

    public AssignmentsEndPoint(AssignScheduleUseCase useCase, AssignmentGateway assignments, EmployeeGateway employees, ScheduleGateway schedules, Site site) {
        this.useCase = useCase;
        this.assignments = assignments;
        this.employees = employees;
        this.schedules = schedules;
        this.site = site;
    }

    @Override
    public void handle(Context context) {
        show(context, AssignmentForm.to(Query.of(context).get("schedule"), site.today()), Map.of());
    }

    public void create(Context context) {
        AssignmentForm form = AssignmentForm.of(new Form(context.formParamMap()), employees.all());
        Map<String, String> errors = form.validate().isEmpty() ? refusalOf(form) : form.validate();
        if (errors.isEmpty()) context.redirect(new Query("/assignments", Map.of("created", new Holders(employees.all()).of(form.toAssignment().assignee()))).toString(), HttpStatus.SEE_OTHER);
        else show(context.status(400), form, errors);
    }

    private Map<String, String> refusalOf(AssignmentForm form) {
        try {
            useCase.execute(form.toAssignment());
            return Map.of();
        } catch (RefusedException e) {
            String written = form.toDepartment() ? form.department() : form.code();
            return Map.of(e.refusal() == Refusal.SCHEDULE_NOT_FOUND ? "schedule" : "assignee", new RefusalText(employees.all()).of(e.refusal(), written));
        }
    }

    private void show(Context context, AssignmentForm form, Map<String, String> errors) {
        site.show(context, "assignments", AssignmentsPage.of(assignments.all(), employees.all(), schedules.all(), form, errors, Query.of(context).with("created", "")));
    }
}
