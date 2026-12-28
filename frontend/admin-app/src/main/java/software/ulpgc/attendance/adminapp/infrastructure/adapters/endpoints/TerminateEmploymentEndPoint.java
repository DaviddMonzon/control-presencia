package software.ulpgc.attendance.adminapp.infrastructure.adapters.endpoints;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import io.javalin.http.HttpStatus;
import software.ulpgc.attendance.adminapp.architecture.ports.EmployeeGateway;
import software.ulpgc.attendance.adminapp.architecture.ports.RefusedException;
import software.ulpgc.attendance.adminapp.architecture.usecases.TerminateEmploymentUseCase;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.EmployeePanel;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Form;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.Query;
import software.ulpgc.attendance.adminapp.infrastructure.adapters.pages.RefusalText;

import java.time.LocalDate;
import java.util.Map;

public class TerminateEmploymentEndPoint implements Handler {
    private final TerminateEmploymentUseCase useCase;
    private final EmployeeGateway employees;
    private final EmployeesView view;

    public TerminateEmploymentEndPoint(TerminateEmploymentUseCase useCase, EmployeeGateway employees, EmployeesView view) {
        this.useCase = useCase;
        this.employees = employees;
        this.view = view;
    }

    @Override
    public void handle(Context context) {
        String code = context.pathParam("code");
        String lastDay = new Form(context.formParamMap()).get("lastDay");
        String error = employees.all().stream().filter(employee -> employee.code().equalsIgnoreCase(code)).findFirst()
                .map(employee -> EmployeePanel.errorOf(employee, lastDay)).filter(found -> !found.isEmpty()).orElseGet(() -> refusalOf(code, lastDay));
        Query selected = new Query("/employees", Map.of("selected", code));
        if (error.isEmpty()) context.redirect(selected.toString(), HttpStatus.SEE_OTHER);
        else view.show(context.status(400), selected, null, Map.of("lastDay", error), lastDay);
    }

    private String refusalOf(String code, String lastDay) {
        try {
            useCase.execute(code, LocalDate.parse(lastDay));
            return "";
        } catch (RefusedException e) {
            return new RefusalText(employees.all()).of(e.refusal(), code);
        }
    }
}
