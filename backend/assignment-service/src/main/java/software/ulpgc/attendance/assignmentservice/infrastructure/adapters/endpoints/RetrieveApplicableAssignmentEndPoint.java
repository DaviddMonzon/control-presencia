package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.assignmentservice.architecture.usecases.RetrieveApplicableAssignmentUseCase;
import software.ulpgc.attendance.assignmentservice.infrastructure.adapters.dtos.AssignmentDto;
import software.ulpgc.attendance.assignmentservice.infrastructure.adapters.dtos.Fields;

import java.time.LocalDate;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RetrieveApplicableAssignmentEndPoint implements Handler {
    private final RetrieveApplicableAssignmentUseCase useCase;

    public RetrieveApplicableAssignmentEndPoint(RetrieveApplicableAssignmentUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        LocalDate date = Fields.date(context.queryParam("date"), "date");
        AssignmentDto applicable = AssignmentDto.from(useCase.execute(context.pathParam("code"), date));
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(applicable));
    }
}
