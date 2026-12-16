package software.ulpgc.attendance.clockingservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.clockingservice.architecture.model.Clocking;
import software.ulpgc.attendance.clockingservice.architecture.usecases.RegisterOfflineClockingUseCase;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos.ClockingDto;

import java.util.Map;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RegisterOfflineClockingEndPoint implements Handler {
    private final RegisterOfflineClockingUseCase useCase;

    public RegisterOfflineClockingEndPoint(RegisterOfflineClockingUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        String id = useCase.execute(clockingOf(context));
        context.status(201).contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("id", id)));
    }

    private static Clocking clockingOf(Context context) {
        return Optional.ofNullable(new Gson().fromJson(context.body(), ClockingDto.class))
                .orElseThrow(() -> new IllegalArgumentException("Missing clocking"))
                .toClocking();
    }
}
