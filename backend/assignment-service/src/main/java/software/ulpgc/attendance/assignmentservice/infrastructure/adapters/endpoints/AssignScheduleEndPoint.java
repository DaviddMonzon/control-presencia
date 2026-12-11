package software.ulpgc.attendance.assignmentservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.assignmentservice.architecture.model.Assignment;
import software.ulpgc.attendance.assignmentservice.architecture.usecases.AssignScheduleUseCase;
import software.ulpgc.attendance.assignmentservice.infrastructure.adapters.dtos.AssignmentDto;

import java.util.Map;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class AssignScheduleEndPoint implements Handler {
    private final AssignScheduleUseCase useCase;

    public AssignScheduleEndPoint(AssignScheduleUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        String id = useCase.execute(assignmentOf(context));
        context.status(201).contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("id", id)));
    }

    private static Assignment assignmentOf(Context context) {
        return Optional.ofNullable(new Gson().fromJson(context.body(), AssignmentDto.class))
                .orElseThrow(() -> new IllegalArgumentException("Missing assignment"))
                .toAssignment();
    }
}
