package software.ulpgc.attendance.employeeservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.employeeservice.architecture.usecases.RetrieveEmployeeUseCase;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.dtos.EmployeeDto;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RetrieveEmployeeEndPoint implements Handler {
    private final RetrieveEmployeeUseCase useCase;

    public RetrieveEmployeeEndPoint(RetrieveEmployeeUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(EmployeeDto.from(useCase.execute(context.pathParam("code")))));
    }
}
