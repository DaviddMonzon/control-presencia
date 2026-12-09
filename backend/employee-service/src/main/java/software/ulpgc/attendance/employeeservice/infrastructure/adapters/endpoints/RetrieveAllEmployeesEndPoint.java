package software.ulpgc.attendance.employeeservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.employeeservice.architecture.usecases.RetrieveAllEmployeesUseCase;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.dtos.EmployeeDto;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RetrieveAllEmployeesEndPoint implements Handler {
    private final RetrieveAllEmployeesUseCase useCase;

    public RetrieveAllEmployeesEndPoint(RetrieveAllEmployeesUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON)
                .result(new Gson().toJson(useCase.execute().stream().map(EmployeeDto::from).toList()));
    }
}
