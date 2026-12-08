package software.ulpgc.attendance.employeeservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.employeeservice.architecture.model.Employee;
import software.ulpgc.attendance.employeeservice.architecture.usecases.CreateEmployeeUseCase;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.dtos.EmployeeDto;

import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class CreateEmployeeEndPoint implements Handler {
    private final CreateEmployeeUseCase useCase;

    public CreateEmployeeEndPoint(CreateEmployeeUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        Employee employee = employeeOf(context);
        useCase.execute(employee);
        context.status(201).contentType(APPLICATION_JSON).result(new Gson().toJson(EmployeeDto.from(employee)));
    }

    private static Employee employeeOf(Context context) {
        return Optional.ofNullable(new Gson().fromJson(context.body(), EmployeeDto.class))
                .orElseThrow(() -> new IllegalArgumentException("Missing employee"))
                .toEmployee();
    }
}
