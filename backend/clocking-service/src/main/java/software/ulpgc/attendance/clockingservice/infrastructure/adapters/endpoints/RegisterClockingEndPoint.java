package software.ulpgc.attendance.clockingservice.infrastructure.adapters.endpoints;

import com.google.gson.Gson;
import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.attendance.clockingservice.architecture.usecases.RegisterClockingUseCase;
import software.ulpgc.attendance.clockingservice.infrastructure.adapters.dtos.ClockingRequestDto;

import java.util.Map;
import java.util.Optional;

import static io.javalin.http.ContentType.APPLICATION_JSON;

public class RegisterClockingEndPoint implements Handler {
    private final RegisterClockingUseCase useCase;

    public RegisterClockingEndPoint(RegisterClockingUseCase useCase) {
        this.useCase = useCase;
    }

    @Override
    public void handle(Context context) {
        ClockingRequestDto request = requestOf(context);
        String id = useCase.execute(request.code(), request.clockingType(), request.clockingOrigin());
        context.status(201).contentType(APPLICATION_JSON).result(new Gson().toJson(Map.of("id", id)));
    }

    private static ClockingRequestDto requestOf(Context context) {
        return Optional.ofNullable(new Gson().fromJson(context.body(), ClockingRequestDto.class))
                .orElseThrow(() -> new IllegalArgumentException("Missing clocking"));
    }
}
