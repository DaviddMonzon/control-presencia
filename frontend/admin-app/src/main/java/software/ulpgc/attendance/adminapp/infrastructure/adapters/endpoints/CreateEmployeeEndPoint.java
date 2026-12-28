package software.ulpgc.attendance.adminapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.HttpStatus;
import software.ulpgc.attendance.adminapp.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.adminapp.architecture.ports.RefusedException;
import software.ulpgc.attendance.adminapp.architecture.usecases.CreateEmployeeUseCase;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.EmployeeForm;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Form;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Query;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.RefusalText;

import java.util.Map;

public class CreateEmployeeEndPoint implements Handler {
    private final CreateEmployeeUseCase useCase;
    private final EmployeeGateway employees;
    private final EmployeesView view;

    public CreateEmployeeEndPoint(CreateEmployeeUseCase useCase, EmployeeGateway employees, EmployeesView view) {
        this.useCase = useCase;
        this.employees = employees;
        this.view = view;
    }

    @Override
    public void handle(Context context) {
        EmployeeForm form = EmployeeForm.of(new Form(context.formParamMap()));
        Map<String, String> errors = form.validate().isEmpty() ? refusalOf(form) : form.validate();
        if (errors.isEmpty()) context.redirect("/employees?selected=" + form.code(), HttpStatus.SEE_OTHER);
        else view.show(context.status(400), new Query("/employees", Map.of()), form, errors, "");
    }

    private Map<String, String> refusalOf(EmployeeForm form) {
        try {
            useCase.execute(form.toEmployee());
            return Map.of();
        } catch (RefusedException e) {
            return Map.of("code", new RefusalText(employees.all()).of(e.refusal(), form.code()));
        }
    }
}
