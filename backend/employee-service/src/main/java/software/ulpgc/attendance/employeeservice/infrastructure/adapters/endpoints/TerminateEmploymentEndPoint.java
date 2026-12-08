package software.ulpgc.attendance.employeeservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.employeeservice.architecture.usecases.TerminateEmploymentUseCase;
import software.ulpgc.attendance.employeeservice.infrastructure.adapters.dtos.EmployeeDto;

import java.time.LocalDate;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;
import static software.ulpgc.attendance.employeeservice.infrastructure.adapters.dtos.Fields.required;

public class TerminateEmploymentEndPoint implements Handler {
    private final TerminateEmploymentUseCase useCase;

    public TerminateEmploymentEndPoint(TerminateEmploymentUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        EmployeeDto terminated = EmployeeDto.from(useCase.execute(context.pathParam("code"), dateOf(context)));
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(terminated));
    }

    private static LocalDate dateOf(Context context) {
        Termination termination = Optional.ofNullable(new Gson().fromJson(context.body(), Termination.class))
                .orElseThrow(() -> new IllegalArgumentException("Missing termination"));
        return EmployeeDto.dateOf(required(termination.date(), "date"), "date");
    }

    private record Termination(String date) {
    }
}
