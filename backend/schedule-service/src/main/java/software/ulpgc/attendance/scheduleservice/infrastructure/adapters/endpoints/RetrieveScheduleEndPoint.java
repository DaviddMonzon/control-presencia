package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.scheduleservice.architecture.usecases.RetrieveScheduleUseCase;
import software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos.ScheduleDto;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RetrieveScheduleEndPoint implements Handler {
    private final RetrieveScheduleUseCase useCase;

    public RetrieveScheduleEndPoint(RetrieveScheduleUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        String id = context.pathParam("id");
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(ScheduleDto.from(id, useCase.execute(id))));
    }
}
