package software.ulpgc.attendance.scheduleservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.scheduleservice.architecture.model.Schedule;
import software.ulpgc.attendance.scheduleservice.architecture.usecases.CreateScheduleUseCase;
import software.ulpgc.attendance.scheduleservice.infrastructure.adapters.dtos.ScheduleDto;

import java.util.Map;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class CreateScheduleEndPoint implements Handler {
    private final CreateScheduleUseCase useCase;

    public CreateScheduleEndPoint(CreateScheduleUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        context.status(201).contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("id", useCase.execute(scheduleOf(context)))));
    }

    private static Schedule scheduleOf(Context context) {
        return Optional.ofNullable(new Gson().fromJson(context.body(), ScheduleDto.class))
                .orElseThrow(() -> new IllegalArgumentException("Missing schedule"))
                .toSchedule();
    }
}
