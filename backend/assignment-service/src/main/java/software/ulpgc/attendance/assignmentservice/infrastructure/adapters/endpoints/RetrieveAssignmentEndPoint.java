package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.assignmentservice.architecture.usecases.RetrieveAssignmentUseCase;
import software.ulpgc.attendance.assignmentservice.infrastructure.adapters.dtos.AssignmentDto;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RetrieveAssignmentEndPoint implements Handler {
    private final RetrieveAssignmentUseCase useCase;

    public RetrieveAssignmentEndPoint(RetrieveAssignmentUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        String id = context.pathParam("id");
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(AssignmentDto.from(id, useCase.execute(id))));
    }
}
