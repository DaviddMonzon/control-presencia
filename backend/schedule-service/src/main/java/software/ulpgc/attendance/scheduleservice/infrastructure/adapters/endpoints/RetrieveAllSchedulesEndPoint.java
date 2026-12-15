package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.scheduleservice.architecture.usecases.RetrieveAllSchedulesUseCase;
import software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos.ScheduleDto;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RetrieveAllSchedulesEndPoint implements Handler {
    private final RetrieveAllSchedulesUseCase useCase;

    public RetrieveAllSchedulesEndPoint(RetrieveAllSchedulesUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.contentType(APPLICATION_JSON).result(new Gson().toJson(useCase.execute().entrySet().stream()
                .map(entry -> ScheduleDto.from(entry.getKey(), entry.getValue()))
                .toList()));
    }
}
