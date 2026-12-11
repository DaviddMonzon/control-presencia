package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.assignmentservice.architecture.model.Department;
import software.ulpgc.attendance.assignmentservice.architecture.usecases.RetrieveAssignmentHistoryUseCase;
import software.ulpgc.attendance.assignmentservice.infrastructure.adapters.dtos.AssignmentDto;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RetrieveDepartmentAssignmentsEndPoint implements Handler {
    private final RetrieveAssignmentHistoryUseCase useCase;

    public RetrieveDepartmentAssignmentsEndPoint(RetrieveAssignmentHistoryUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON)
                .result(new Gson().toJson(AssignmentDto.allFrom(useCase.execute(new Department(context.pathParam("name"))))));
    }
}
